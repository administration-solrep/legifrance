package fr.gouv.lf.search.builder.code;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation.Builder.ContainerBuilder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import com.google.common.collect.ImmutableMap;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static fr.gouv.lf.search.fond.SearchGlobalConstant.REVERSE_AGGREGATION_NAME;

public class CodeStateFilteredAggregationBuilder implements FilteredAggregationBuilder {

  private RechercheSpecifiqueDTO recherche;
  private final FondConfiguration fondConfiguration;

  public CodeStateFilteredAggregationBuilder(FondConfiguration fondConfiguration) {
      this.fondConfiguration = fondConfiguration;
  }

  @Override
  public FilteredAggregationBuilder withRecherche(RechercheSpecifiqueDTO recherche) {
      this.recherche = recherche;
      return this;
  }

  @Override
  public ImmutableMap<String, Aggregation> build() {
	  Map<String, Aggregation> builders = new HashMap<>();
      for (NestedConfiguration nestedConfiguration : fondConfiguration.getNestedConfigurations()) {
        BoolQuery.Builder nestedQuery = generateQuery(nestedConfiguration);
        nestedQuery.filter(getFiltersForNested(nestedConfiguration).build()._toQuery());

        if (NestedField.TEXTESTITLES.equals(nestedConfiguration.getNestedField())) {
            nestedQuery = new BoolQuery.Builder().must(mq -> mq.matchAll(ma -> ma));
        }

        ContainerBuilder nestedFilteredAggregation = new Aggregation.Builder()
    			.filter(nestedQuery.build()._toQuery())
    			;

    	fieldsAggregationsFromNestedConfiguration(nestedConfiguration)
        .forEach(nestedFilteredAggregation::aggregations);

        Aggregation aggBuilder = Aggregation.of(a -> a
        		.nested(na -> na.path(nestedConfiguration.getNestedField().getValue()))
        		.aggregations("filter" + nestedConfiguration.getNestedField().getValue(), nestedFilteredAggregation.build())
        		);
        builders.put("nested" + nestedConfiguration.getNestedField().getValue(), aggBuilder);
      }
      return ImmutableMap.copyOf(builders);
  }

  private ImmutableMap<String, Aggregation> fieldsAggregationsFromNestedConfiguration(
        NestedConfiguration nestedConfiguration) {
      if (NestedField.ARTICLES.equals(nestedConfiguration.getNestedField())) {
    	return ImmutableMap.of(CodeFacet.ARTICLE_LEGAL_STATUS.getName(),
    			Aggregation.of(a -> a.terms(ta -> ta
    					.field(CodeFacet.ARTICLE_LEGAL_STATUS.getField())
    					.size(200))));
      }
      if (NestedField.TEXTESTITLES.equals(nestedConfiguration.getNestedField())) {
    	  return ImmutableMap.of(
    			  CodeFacet.TEXT_LEGAL_STATUS.getName(),
    			  Aggregation.of(a -> a.terms(ta -> ta.field(CodeFacet.TEXT_LEGAL_STATUS.getField()).size(100))
    					  .aggregations(REVERSE_AGGREGATION_NAME, Aggregation.of(sa -> sa.reverseNested(rna -> rna)))),
    			  CodeFacet.TEXT_NOM_CODE.getName(),
    			  Aggregation.of(a -> a.terms(ta -> ta.field(CodeFacet.TEXT_NOM_CODE.getField()).size(200))
    					  .aggregations(REVERSE_AGGREGATION_NAME, Aggregation.of(sa -> sa.reverseNested(rna -> rna))))
    			  );
      }
      return ImmutableMap.of();
  }

  private BoolQuery.Builder getFiltersForNested(NestedConfiguration nestedConfiguration) {
      BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
      if (NestedField.ARTICLES.equals(nestedConfiguration.getNestedField())) {
        boolQueryBuilder.must((QueryBuilderUtils.shouldMultiTerm("articles.origine",
          fondConfiguration.getOrigines())));
      }
      if (NestedField.TEXTESTITLES.equals(nestedConfiguration.getNestedField())) {
        boolQueryBuilder.must(QueryBuilderUtils.shouldMultiTerm("textTitles.nature",
              fondConfiguration.getNatures()));
      }
      recherche.getFiltres().stream()
            .map(filtre -> fondConfiguration.getFilterBuilder().withFilter(filtre)
                  .buildESNestedFilterRequest(nestedConfiguration))
            .filter(Objects::nonNull).forEach(boolQueryBuilder::must);
      return boolQueryBuilder;
  }

  private BoolQuery.Builder generateQuery(NestedConfiguration nestedConfiguration) {
      return fondConfiguration.getRequestAndQueryBuilder().withFond(recherche)
            .generateBoolQueryForNestedAggregation(nestedConfiguration);
  }
}
