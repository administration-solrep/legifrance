package fr.gouv.lf.search.builder;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.fond.NestedConfiguration;

public interface ChampBuilder {

  BoolQuery.Builder buildESRequest();

  BoolQuery.Builder buildNestedESRequest();

  ChampBuilder withChamps(List<ChampDTO> champ);

  ChampBuilder withOperateur(Operateur operateur);

  ChampBuilder withNestedConfiguration(NestedConfiguration nestedConfiguration);

  Set<Query> buildSearchIdRequest(
        Function<TargetType, Map<String, Float>> lambdaToGetFields);
}
