package fr.gouv.lf.search.builder.jorf;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation.Builder.ContainerBuilder;
import co.elastic.clients.elasticsearch._types.aggregations.TermsAggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import com.google.common.collect.ImmutableMap;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class JorfFilteredAggregationBuilder implements FilteredAggregationBuilder {

  private RechercheSpecifiqueDTO recherche;
  private final FondConfiguration fondConfiguration;

  public JorfFilteredAggregationBuilder(FondConfiguration fondConfiguration) {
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

      ContainerBuilder nestedFilteredAggregation = new Aggregation.Builder()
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

    // Ajout des Aggregations
    addAggregation(builders);

    return ImmutableMap.copyOf(builders);
  }

  private ImmutableMap<String, Aggregation> fieldsAggregationsFromNestedConfiguration(
    NestedConfiguration nestedConfiguration) {
    if (NestedField.ARTICLES.equals(nestedConfiguration.getNestedField())) {
      return ImmutableMap.of(
        JorfFacet.ARTICLE_LEGAL_STATUS.getName(), TermsAggregation.of(ta -> ta
          .field(JorfFacet.ARTICLE_LEGAL_STATUS.getField())
          .size(200)
          .minDocCount(0)
        )._toAggregation()
      );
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

  private void addAggregation(Map<String, Aggregation> builders){
    // NATURE
    builders.put(JorfFacet.NATURE.getName(),
      TermsAggregation.of(ta -> ta.field(JorfFacet.NATURE.getField()).size(100))._toAggregation());

    // EMETTEUR
    builders.put(JorfFacet.EMETTEUR.getName(),
      TermsAggregation.of(ta -> ta.field(JorfFacet.EMETTEUR.getField()).size(500))._toAggregation());

    // AUTORITE
    builders.put(JorfFacet.AUTORITE.getName(),
      TermsAggregation.of(ta -> ta.field(JorfFacet.AUTORITE.getField()).size(500))._toAggregation());
  }
}
