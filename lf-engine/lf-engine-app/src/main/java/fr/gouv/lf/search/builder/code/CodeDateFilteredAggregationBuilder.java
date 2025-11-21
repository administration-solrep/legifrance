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

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CodeDateFilteredAggregationBuilder implements FilteredAggregationBuilder {

  private RechercheSpecifiqueDTO recherche;
  private final FondConfiguration fondConfiguration;

  public CodeDateFilteredAggregationBuilder(FondConfiguration fondConfiguration) {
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
        if (NestedField.TEXTESTITLES.equals(nestedConfiguration.getNestedField())) {
        	builders.put(CodeFacet.NOM_CODE.getName(),
        			Aggregation.of(a -> a.terms(ta -> ta.field(CodeFacet.NOM_CODE.getField()).size(200)))
        			);
        }
        else {
        	BoolQuery.Builder nestedQuery = generateQuery(nestedConfiguration);
        	nestedQuery.filter(getFiltersForNested(nestedConfiguration).build()._toQuery());

        	ContainerBuilder nestedFilteredAggregation = new Aggregation.Builder()
        			.filter(nestedQuery.build()._toQuery())
        			;

        	fieldsAggregationsFromNestedConfiguration(nestedConfiguration)
            .forEach(nestedFilteredAggregation::aggregations);

        	Aggregation aggBuilder = new Aggregation.Builder().nested(n -> n
        			.path(nestedConfiguration.getNestedField().getValue()))
        			.aggregations("filter" + nestedConfiguration.getNestedField().getValue(), nestedFilteredAggregation.build())
        			.build();

        	builders.put("nested" + nestedConfiguration.getNestedField().getValue(), aggBuilder);
        }
      }
      return ImmutableMap.copyOf(builders);
  }

  private ImmutableMap<String, Aggregation> fieldsAggregationsFromNestedConfiguration(
        NestedConfiguration nestedConfiguration) {
      if (NestedField.ARTICLES.equals(nestedConfiguration.getNestedField())) {
        return ImmutableMap.of(CodeFacet.ARTICLE_LEGAL_STATUS.getName(),
        		new Aggregation.Builder().terms(tq -> tq
        		.field(CodeFacet.ARTICLE_LEGAL_STATUS.getField())
        		.size(200)
        		)
        		.build());
      }
      return ImmutableMap.of();
  }

  private BoolQuery.Builder getFiltersForNested(NestedConfiguration nestedConfiguration) {
      BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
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
