package fr.gouv.lf.search.builder.kali;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.AggregationBuilders;
import co.elastic.clients.elasticsearch._types.aggregations.TermsAggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.google.common.collect.ImmutableMap;
import fr.gouv.lf.commons.core.enums.TextesBase;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class KaliFilteredAggregationBuilder implements FilteredAggregationBuilder {

  private RechercheSpecifiqueDTO recherche;
  private final FondConfiguration fondConfiguration;

  public KaliFilteredAggregationBuilder(FondConfiguration fondConfiguration) {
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

    builders.put(KaliFacet.LEGAL_STATUS.getName(),
      TermsAggregation.of(ta -> ta
        .field(KaliFacet.LEGAL_STATUS.getField())
        .size(200)
        .minDocCount(0)
      )._toAggregation()
    );

    builders.put(KaliFacet.ACTIVITE.getName(),
      TermsAggregation.of(ta -> ta
        .field(KaliFacet.ACTIVITE.getField())
        .size(1000)
        .minDocCount(0)
      )._toAggregation()
    );

    builders.put(KaliFacet.TEXTE_BASE.getName(),
      TermsAggregation.of(ta -> ta
        .field(KaliFacet.TEXTE_BASE.getField())
        .size(1000)
        .minDocCount(0)
        .include(builder -> builder.terms(List.of(TextesBase.TEXTE_BASE.name())))
      )._toAggregation()
    );

    return ImmutableMap.copyOf(builders);
  }

  private ImmutableMap<String, Aggregation> fieldsAggregationsFromNestedConfiguration(
    NestedConfiguration nestedConfiguration) {
    if (NestedField.ARTICLES.equals(nestedConfiguration.getNestedField())) {
      return ImmutableMap.of(KaliFacet.ARTICLE_LEGAL_STATUS.getName(),
        AggregationBuilders.terms(builder -> builder
          .size(200)
          .minDocCount(0)
          .field("articles.etat"))
      );
    }
    return ImmutableMap.of();
  }

  private BoolQuery.Builder getFiltersForNested(NestedConfiguration nestedConfiguration) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    recherche.getFiltres().stream()
      .map(filtre -> fondConfiguration.getFilterBuilder()
        .withFilter(filtre)
        .buildESNestedFilterRequest(nestedConfiguration))
      .filter(Objects::nonNull).forEach(boolQueryBuilder::must);
    return boolQueryBuilder;
  }

  private BoolQuery.Builder generateQuery(NestedConfiguration nestedConfiguration) {
    return fondConfiguration.getRequestAndQueryBuilder().withFond(recherche)
      .generateBoolQueryForNestedAggregation(nestedConfiguration);
  }
}
