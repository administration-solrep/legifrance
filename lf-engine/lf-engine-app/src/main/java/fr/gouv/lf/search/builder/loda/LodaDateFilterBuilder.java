package fr.gouv.lf.search.builder.loda;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.EnumUtils;

public class LodaDateFilterBuilder extends DefaultFilterBuilder {

  public LodaDateFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
    LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet();
    if (facette != null) {
      switch (facette) {
        case NATURE:
          return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), "nature");
        case DATE_SIGNATURE:
          return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "dateTexte");
        case DATE_PUBLICATION:
          return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "datePubli");

        case DATE_VERSION:
          BoolQuery.Builder dateVersionQuery = new BoolQuery.Builder();
          dateVersionQuery.must(
            RangeQuery.of(rq -> rq.date(drq -> drq
              .field("dateDebutVersion").lte(""+filtreDTO.getSingleDate().getTime())))._toQuery()
          );

          dateVersionQuery.must(
            RangeQuery.of(rq -> rq.date(drq -> drq
              .field("dateFinVersion").gt(""+filtreDTO.getSingleDate().getTime())))._toQuery()
          );

          return dateVersionQuery.build()._toQuery();
        case NOR:
          return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "nor");
        case ADVANCED_TEXTE_ID:
          return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "id");
        case NUM_TEXTE:
          return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "num");
        case NUM_ARTICLE:
          return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
            EsField.ARTICLES_NUM.getEsFieldName());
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
    if ("FOND".equals(filtreDTO.getFacette())) {
      return null;
    } else if (!EnumUtils.isValidEnum(LawDecreeFacet.class, filtreDTO.getFacette())) {
      throw new BusinessException(
        "La facette " + filtreDTO.getFacette() + " n'existe pas dans legi");
    }
    return LawDecreeFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet();
    if (LawDecreeFacet.DATE_VERSION.equals(facette) && filtreDTO.getSingleDate() != null) {
      BoolQuery.Builder dateQueryBuilder = new BoolQuery.Builder();
      BoolQuery.Builder nullDateQueryBuilder = new BoolQuery.Builder();

      dateQueryBuilder.must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("dateDebut")
            .lte(""+filtreDTO.getSingleDate().getTime())))._toQuery()
        )
        .must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("dateFin")
            .gt(""+filtreDTO.getSingleDate().getTime())))._toQuery()
        );

      nullDateQueryBuilder.must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("dateDebut")
            .gte(""+LegifranceDateUtils.getNullValue().getTime())))._toQuery()
        )
        .must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("dateFin")
            .gte(""+LegifranceDateUtils.getNullValue().getTime())))._toQuery()
        );

      boolQueryBuilder
        .should(dateQueryBuilder.build()._toQuery())
        .should(nullDateQueryBuilder.build()._toQuery())
        .minimumShouldMatch("1");

    } else if (LawDecreeFacet.NUM_ARTICLE.equals(
      facette) && ResultConfiguration.ARTICLES_LEGI.equals(config)) {
      boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), EsField.NUM.getEsFieldName()));
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet();
    if (LawDecreeFacet.DATE_VERSION.equals(facette) && filtreDTO.getSingleDate() != null) {
      BoolQuery.Builder dateQueryBuilder = new BoolQuery.Builder();
      BoolQuery.Builder nullDateQueryBuilder = new BoolQuery.Builder();

      dateQueryBuilder.must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("articles.dateDebut").lte(""+filtreDTO.getSingleDate().getTime())))._toQuery()
        )
        .must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("articles.dateFin").gt(""+filtreDTO.getSingleDate().getTime())))._toQuery()
        );

      nullDateQueryBuilder.must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("articles.dateDebut").gte(""+LegifranceDateUtils.getNullValue().getTime()))
          )._toQuery()
        )
        .must(
          RangeQuery.of(rq -> rq.date(drq -> drq
            .field("articles.dateFin").gte(""+LegifranceDateUtils.getNullValue().getTime()))
          )._toQuery()
        );

      boolQueryBuilder
        .should(dateQueryBuilder.build()._toQuery())
        .should(nullDateQueryBuilder.build()._toQuery()).minimumShouldMatch("1");
    } else if (LawDecreeFacet.NUM_ARTICLE.equals(facette)) {
      boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "articles.num"));
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

}
