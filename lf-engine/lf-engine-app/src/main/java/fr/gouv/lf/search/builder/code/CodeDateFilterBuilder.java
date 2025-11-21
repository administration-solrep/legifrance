package fr.gouv.lf.search.builder.code;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.QueryParserUtil;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.EnumUtils;

import java.util.ArrayList;
import java.util.List;

public class CodeDateFilterBuilder extends DefaultFilterBuilder {

  public CodeDateFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
    CodeFacet facette = (CodeFacet) convertFiltreToFacet();
    if (facette != null) {
      switch (facette) {
        case NOM_CODE:
          return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
            EsField.TITRE_LONG.getEsFieldName());
        case DATE_VERSION:
          BoolQuery.Builder dateVersionQuery = new BoolQuery.Builder();
          dateVersionQuery.must(RangeQuery.of(rq -> rq.date(drq -> drq
            .field("dateDebutVersion").lte(""+filtreDTO.getSingleDate().getTime())))._toQuery());
          dateVersionQuery.must(RangeQuery.of(rq -> rq.date(drq -> drq
            .field("dateFinVersion").gt(""+filtreDTO.getSingleDate().getTime())))._toQuery());
          return dateVersionQuery.build()._toQuery();
        case NUM_ARTICLE:
          String numArticleToSanitize = filtreDTO.getValeurs().getFirst();
          return WildcardQuery.of(wq -> wq.field("articlesNum").value(QueryParserUtil.escapeSpecialCharacters(numArticleToSanitize, TargetType.NUM_ARTICLE)))._toQuery();
        default:
          break;
      }
    }
    return MatchQuery.of(ma -> ma)._toQuery();
  }

  protected void assertBuilderComplete() {
    if (filtreDTO == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(), "filtreDTO");
    }
  }

  @Override
  public EnumFacet convertFiltreToFacet() {
    assertBuilderComplete();
    if ("FOND".equals(filtreDTO.getFacette())) {
      return null;
    } else if (!EnumUtils.isValidEnum(CodeFacet.class, filtreDTO.getFacette())) {
      throw new BusinessException(
        "La facette " + filtreDTO.getFacette() + " n'existe pas dans legi");
    }
    return CodeFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    CodeFacet facette = (CodeFacet) convertFiltreToFacet();
    if (CodeFacet.DATE_VERSION.equals(facette) && filtreDTO.getSingleDate() != null) {
      boolQueryBuilder
        .must(RangeQuery.of(rq -> rq.date(drq -> drq
          .field("dateDebut").lte(""+filtreDTO.getSingleDate().getTime())))._toQuery())
        .must(RangeQuery.of(rq -> rq.date(drq -> drq
          .field("dateFin").gt(""+filtreDTO.getSingleDate().getTime())))._toQuery());
    } else if (CodeFacet.NUM_ARTICLE.equals(facette)) {
      List<String> nums = filtreDTO.getValeurs();
      List<String> numsSanitize = new ArrayList<>();
      for(String num : nums) {
        num = QueryParserUtil.escapeSpecialCharacters(num, TargetType.NUM_ARTICLE);
        numsSanitize.add(num);
      }
      boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(numsSanitize, "num"));
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    if (NestedField.ARTICLES.equals(config.getNestedField())) {
      return buildArticlesFilterRequest();
    }
    return null;
  }

  private Query buildArticlesFilterRequest() {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    CodeFacet facette = (CodeFacet) convertFiltreToFacet();
    if (CodeFacet.DATE_VERSION.equals(facette) && filtreDTO.getSingleDate() != null) {
      BoolQuery.Builder dateQueryBuilder = new BoolQuery.Builder();
      BoolQuery.Builder nullDateQueryBuilder = new BoolQuery.Builder();

      dateQueryBuilder
        .must(RangeQuery.of(rq -> rq.date(drq -> drq
          .field("articles.dateDebut").lte(""+filtreDTO.getSingleDate().getTime())))._toQuery())
        .must(RangeQuery.of(rq -> rq.date(drq -> drq
          .field("articles.dateFin").gt(""+filtreDTO.getSingleDate().getTime())))._toQuery());

      nullDateQueryBuilder
        .must(RangeQuery.of(rq -> rq.date(drq -> drq
          .field("articles.dateDebut").gte(""+LegifranceDateUtils.getNullValue().getTime())))._toQuery())
        .must(RangeQuery.of(rq -> rq.date(drq -> drq
          .field("articles.dateFin").gte(""+LegifranceDateUtils.getNullValue().getTime())))._toQuery());

      boolQueryBuilder
        .should(dateQueryBuilder.build()._toQuery())
        .should(nullDateQueryBuilder.build()._toQuery())
        .minimumShouldMatch("1");

    } else if (CodeFacet.NUM_ARTICLE.equals(facette)) {
      boolQueryBuilder.must(WildcardQuery.of(wq -> wq
          .field("articles.num")
          .value(QueryParserUtil.escapeSpecialCharacters(filtreDTO.getValeurs().getFirst(),TargetType.NUM_ARTICLE))
        )._toQuery()
      );
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

}
