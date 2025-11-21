package fr.gouv.lf.search.builder.acco;

import java.util.Arrays;

import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.StringUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.SimpleQueryStringFlag;
import co.elastic.clients.elasticsearch._types.query_dsl.SimpleQueryStringQuery;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;

public class AccoFilterBuilder extends DefaultFilterBuilder {

  public AccoFilterBuilder(FondConfiguration fondConfiguration) {
      super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
      AccoFacet facette = (AccoFacet) convertFiltreToFacet();
      if (facette != null) {
        switch (facette) {
        case ACTIVITE_PRINCIPALE:
            return QueryBuilderUtils.buildSimpleQueryStringCriteria(filtreDTO.getValeurs(),
                  facette.getField(), Operator.And);

        case VILLE:
            return QueryBuilderUtils.buildSimpleQueryStringCriteria(filtreDTO.getValeurs(),
                  facette.getField(), Operator.Or);

        case CODE_APE:
        case IDCC:
        case CODE_POSTAL:
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
                  facette.getField());

        case SIRET_RAISON_SOCIALE:
            String[] fields = StringUtils.split(facette.getField(), "/");
            String queryString = QueryBuilderUtils
                  .forceSanitize(StringUtils.join(filtreDTO.getValeurs(), " "), false);
            SimpleQueryStringQuery.Builder query = new SimpleQueryStringQuery.Builder();
            query.query(queryString);
            query.flags(SimpleQueryStringFlag.Whitespace);
            query.defaultOperator(Operator.And);
            query.fields(Arrays.asList(fields));
            return query.build()._toQuery();
        case DATE_SIGNATURE:
        case DATE_DIFFUSION:
            return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), facette.getField());

        case THEME:
        case SIGNATAIRE:
            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facette.getField());

        default:
            break;
        }
      }
      return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  protected void assertBuilderComplete() {
      if (filtreDTO == null) {
        throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
              "filtreDTO");
      }
  }

  @Override
  public EnumFacet convertFiltreToFacet() {
      assertBuilderComplete();

      return AccoFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
      throw new NotImplementedException("A implémenter avec la recherche unnested");
  }

}
