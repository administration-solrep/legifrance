package fr.gouv.lf.search.builder;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import com.google.common.collect.ImmutableMap;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;

public interface FilteredAggregationBuilder {

  FilteredAggregationBuilder withRecherche(RechercheSpecifiqueDTO recherche);

  ImmutableMap<String, Aggregation> build();

}
