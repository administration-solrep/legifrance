package fr.gouv.lf.search.builder;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.fond.NestedConfiguration;

public interface CritereBuilder {

  CritereBuilder withCriteres(List<CritereDTO> criteres);

  CritereBuilder withOperateur(Operateur previousLevelOperator);

  CritereBuilder withTypeChamp(TargetType typeChamp);

  CritereBuilder withNestedConfiguration(NestedConfiguration nestedConfiguration);

  Set<Query> buildEsRequests();

  Set<Query> buildNestedEsRequests();

  Set<Query> buildSearchIdRequest(
        Function<TargetType, Map<String, Float>> lambdaToGetFields);

}
