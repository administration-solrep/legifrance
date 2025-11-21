package fr.gouv.lf.search.builder.code;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.fond.FondConfiguration;

public class CodeDateCritereBuilder extends DefaultCritereBuilder {

  public CodeDateCritereBuilder(FondConfiguration fondConfiguration) {
      super(fondConfiguration);
  }

  @Override
  protected void createSearchIdRequestCritere(CritereDTO critere,
        Function<TargetType, Map<String, Float>> lambdaToGetFields,
        Set<Query> queries) {
      Map<String, Float> fields = getFields(critere, lambdaToGetFields);
      if (MapUtils.isNotEmpty(fields)) {
        addAllCritereQuery(critere, lambdaToGetFields, queries, fields);
      }
  }

  protected void addAllCritereQuery(CritereDTO critere,
                                    Function<TargetType, Map<String, Float>> lambdaToGetFields,
                                    Set<Query> queries, Map<String, Float> fields){
      addCritereQuery(critere, fields, queries, Operator.And);
      if (CollectionUtils.isNotEmpty(critere.getCriteres())) {
        for(CritereDTO ctr: critere.getCriteres()){
            addAllCritereQuery(ctr, lambdaToGetFields, queries, fields);
        }
      }
  }

}
