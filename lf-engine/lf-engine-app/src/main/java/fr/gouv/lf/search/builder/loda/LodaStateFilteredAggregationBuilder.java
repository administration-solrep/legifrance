package fr.gouv.lf.search.builder.loda;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.AggregationBuilders;
import co.elastic.clients.elasticsearch._types.aggregations.TermsAggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.google.common.collect.ImmutableMap;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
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

public class LodaStateFilteredAggregationBuilder implements FilteredAggregationBuilder {

  private RechercheSpecifiqueDTO recherche;
  private final FondConfiguration fondConfiguration;

  public LodaStateFilteredAggregationBuilder(FondConfiguration fondConfiguration) {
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
        nestedQuery = QueryBuilders.bool().must(QueryBuilders.matchAll().build()._toQuery());
      }

      Aggregation.Builder.ContainerBuilder nestedFilteredAggregation = new Aggregation.Builder()
        .filter(nestedQuery.build()._toQuery());

      fieldsAggregationsFromNestedConfiguration(nestedConfiguration)
        .entrySet().stream().filter(Objects::nonNull)
        .forEach(entry -> nestedFilteredAggregation.aggregations(entry.getKey(), entry.getValue()));

      Aggregation aggBuilder = new Aggregation.Builder()
        .nested(na -> na.path(nestedConfiguration.getNestedField().getValue()))
        .aggregations("filter" + nestedConfiguration.getNestedField().getValue(), nestedFilteredAggregation.build())
        .build();

      builders.put("nested" + nestedConfiguration.getNestedField().getValue(), aggBuilder);
    }
    return ImmutableMap.copyOf(builders);
  }

  private ImmutableMap<String, Aggregation> fieldsAggregationsFromNestedConfiguration(NestedConfiguration nestedConfiguration) {

    if (NestedField.ARTICLES.equals(nestedConfiguration.getNestedField())) {
      return ImmutableMap.of(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName(),
        AggregationBuilders.terms(builder -> builder
          .size(200)
          .minDocCount(0)
          .field(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField())
        )
      );
    }
    if (NestedField.TEXTESTITLES.equals(nestedConfiguration.getNestedField())) {

      Aggregation terms1 = Aggregation.of(b -> b
        .terms(TermsAggregation.of(bd -> bd
            .size(100)
            .minDocCount(0)
            .field(LawDecreeFacet.TEXT_LEGAL_STATUS.getField()))
        )
        .aggregations(REVERSE_AGGREGATION_NAME, AggregationBuilders.reverseNested().build()._toAggregation())
      );

      Aggregation terms2 = Aggregation.of(b -> b
        .terms(bd -> bd
          .size(200)
          .minDocCount(0)
          .field(LawDecreeFacet.TEXT_NATURE.getField())
        ).aggregations(REVERSE_AGGREGATION_NAME, AggregationBuilders.reverseNested().build()._toAggregation())
      );

      return ImmutableMap.of(
        LawDecreeFacet.TEXT_LEGAL_STATUS.getName(), terms1,
        LawDecreeFacet.TEXT_NATURE.getName(), terms2);
    }

    return ImmutableMap.of();
  }

  private BoolQuery.Builder getFiltersForNested(NestedConfiguration nestedConfiguration) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();

    if (NestedField.TEXTESTITLES.equals(nestedConfiguration.getNestedField())) {
      boolQueryBuilder.must((QueryBuilderUtils.shouldMultiTerm("textTitles.nature",
        fondConfiguration.getNatures())));
    }
    recherche.getFiltres().stream()
      .map(filtre -> fondConfiguration.getFilterBuilder().withFilter(filtre)
        .buildESNestedFilterRequest(nestedConfiguration))
      .filter(Objects::nonNull).forEach(boolQueryBuilder::must);
    return boolQueryBuilder;
  }

  private BoolQuery.Builder generateQuery(NestedConfiguration nestedConfiguration) {
    return fondConfiguration.getRequestAndQueryBuilder()
      .withFond(recherche)
      .generateBoolQueryForNestedAggregation(nestedConfiguration);
  }
}
