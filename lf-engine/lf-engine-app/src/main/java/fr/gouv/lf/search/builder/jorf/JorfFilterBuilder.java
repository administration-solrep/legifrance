package fr.gouv.lf.search.builder.jorf;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;

public class JorfFilterBuilder extends DefaultFilterBuilder {

  public JorfFilterBuilder(FondConfiguration fondConfiguration) {
      super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
      JorfFacet facette = (JorfFacet) convertFiltreToFacet();
      if (facette != null) {
        switch (facette) {
        case NATURE:
            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), "nature");
        case DATE_SIGNATURE:
            return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "dateTexte");
        case DATE_PUBLICATION:
            return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "datePubli");
        case EMETTEUR:
            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), "emetteur");
        case AUTORITE:
            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), "autorite");
        case DECORATION:
            return buildDecorationCriteria();
        case DELEGATION:

            if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
              return QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
                    EsField.TITRE_LONG_SEARCH.getEsFieldName(),
                    "\"" + filtreDTO.getValeurs().stream().findFirst().orElse("") + "\"", Operator.And);
            }
            break;
        case MINISTERE:
            if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
              return QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
                    EsField.MINISTERE_SEARCH.getEsFieldName(),
                    filtreDTO.getValeurs().stream().findFirst().orElse(""), Operator.And);
            }
            break;
        case NOR:
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "nor");
        case ADVANCED_TEXTE_ID:
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "id");
        case NUM_TEXTE:
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "num");
        case NUM_ARTICLE:
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "articlesNum");

        default:
            break;
        }
      }
      return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  private Query buildDecorationCriteria() {
      if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
        Map<String, Float> mapField = new HashMap<>();
        mapField.put(EsField.ARTICLES_CONTENU_SEARCH.getEsFieldName(), 2.0f);
        return QueryUtil.getInstance().buildShouldSimpleQueryStringQueryWithCommonsFlag(
              filtreDTO.getValeurs().stream().toArray(String[]::new), mapField, true).build()._toQuery();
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
      if ("DATE_VERSION".equals(filtreDTO.getFacette()) || "FOND".equals(filtreDTO.getFacette())) {
        return null;
      } else if (!EnumUtils.isValidEnum(JorfFacet.class, filtreDTO.getFacette())) {
        throw new BusinessException(
              "La facette " + filtreDTO.getFacette() + " n'existe pas dans jorf");
      } else
        return JorfFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
      JorfFacet facette = (JorfFacet) convertFiltreToFacet();

      BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();

      if (JorfFacet.NUM_ARTICLE.equals(facette)
            && CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
        boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), EsField.NUM.getEsFieldName()));
      }
      return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
      // // TODO A implémenter lors du passage aux nouvelles requêtes
      return null;
  }

}
