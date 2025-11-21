package fr.gouv.lf.search.builder.loda;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;

import java.util.List;

public class LodaStateNestedFilterBuilder implements NestedFilterBuilder {

  private List<FiltreDTO> filtresDTOs;

  private NestedField nestedField;

  @Override
  public NestedFilterBuilder withFilters(List<FiltreDTO> filtresDTOs) {
    this.filtresDTOs = filtresDTOs;
    return this;
  }

  @Override
  public NestedFilterBuilder withNestedField(NestedField nestedField) {
    this.nestedField = nestedField;
    return this;
  }

  @Override
  public Query buildESNestedFilterRequest() {
    if (NestedField.ARTICLES.equals(nestedField)) {
      return buildArticlesFilterRequest();
    }
    if (NestedField.TEXTESTITLES.equals(nestedField)) {
      return buildTextesTitlesFilterRequest();
    }
    return null;
  }

  private Query buildArticlesFilterRequest() {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    for (FiltreDTO filtreDTO : filtresDTOs) {
      LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet(filtreDTO);
      if (LawDecreeFacet.ARTICLE_LEGAL_STATUS.equals(facette)
        && CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
        boolQueryBuilder.must(QueryBuilderUtils.buildShouldMatchesAllWordsQuery(
          filtreDTO.getValeurs().toArray(new String[0]), facette.getField()));

      }
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  private Query buildTextesTitlesFilterRequest() {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    for (FiltreDTO filtreDTO : filtresDTOs) {
      LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet(filtreDTO);
      switch (facette) {
        case NATURE:
        case TEXT_NATURE:
          boolQueryBuilder.must(QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
            LawDecreeFacet.TEXT_NATURE.getField(), filtreDTO.getValeurs(), Operator.And)
          );
          break;
        case TEXT_LEGAL_STATUS:
          boolQueryBuilder.must(QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
            facette.getField(), filtreDTO.getValeurs(), Operator.And)
          );
          break;
        case DATE_SIGNATURE:
          boolQueryBuilder.must(
            QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "textTitles.dateTexte")
          );
          break;
        case DATE_PUBLICATION:
          boolQueryBuilder.must(
            QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "textTitles.datePubli")
          );
          break;
        default:
          break;
      }
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public EnumFacet convertFiltreToFacet(FiltreDTO filtreDTO) {
    if (!EnumUtils.isValidEnum(LawDecreeFacet.class, filtreDTO.getFacette())) {
      throw new BusinessException(
        "La facette " + filtreDTO.getFacette() + " n'existe pas dans code");
    }
    return LawDecreeFacet.valueOf(filtreDTO.getFacette());
  }

}
