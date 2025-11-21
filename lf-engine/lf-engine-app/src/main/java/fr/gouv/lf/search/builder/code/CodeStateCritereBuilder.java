package fr.gouv.lf.search.builder.code;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import org.apache.commons.collections.MapUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.fond.FondConfiguration;

public class CodeStateCritereBuilder extends DefaultCritereBuilder {

  public CodeStateCritereBuilder(FondConfiguration fondConfiguration) {
      super(fondConfiguration);
  }

  @Override
  protected void createSearchIdRequestCritere(CritereDTO critere,
        Function<TargetType, Map<String, Float>> lambdaToGetFields,
        Set<Query> queries) {
      Map<String, Float> fields = getFields(critere, lambdaToGetFields);
      if (MapUtils.isNotEmpty(fields)) {
        addCritereQuery(critere, fields, queries, Operator.And);
      }
  }

}
