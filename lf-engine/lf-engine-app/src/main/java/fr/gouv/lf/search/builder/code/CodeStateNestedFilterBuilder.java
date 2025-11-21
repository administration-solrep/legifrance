package fr.gouv.lf.search.builder.code;

import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.util.QueryBuilderUtils;

public class CodeStateNestedFilterBuilder implements NestedFilterBuilder {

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
        CodeFacet facette = (CodeFacet) convertFiltreToFacet(filtreDTO);

        if (CodeFacet.ARTICLE_LEGAL_STATUS.equals(facette)
              && CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            /*
             * boolQueryBuilder.must(QueryBuilderUtils.buildShouldMatchesAllWordsQuery(
             * filtreDTO.getValeurs().toArray(new String[filtreDTO.getValeurs().size()]),
             * facette.getField()));
             */
            boolQueryBuilder.must(
                  QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facette.getField()));

        }
      }
      return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  private Query buildTextesTitlesFilterRequest() {
      BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
      for (FiltreDTO filtreDTO : filtresDTOs) {
        CodeFacet facette = (CodeFacet) convertFiltreToFacet(filtreDTO);
        if (CodeFacet.TEXT_NOM_CODE.equals(facette)) {
            boolQueryBuilder.must(
                  QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facette.getField()));
        }
        if (CodeFacet.TEXT_LEGAL_STATUS.equals(facette)) {
            /*
             * boolQueryBuilder.must(QueryBuilderUtils.buildShouldMatchesAllWordsQuery(
             * filtreDTO.getValeurs().toArray(new String[filtreDTO.getValeurs().size()]),
             * facette.getField()));
             */
            boolQueryBuilder.must(
                  QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facette.getField()));
        }
      }
      return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public EnumFacet convertFiltreToFacet(FiltreDTO filtreDTO) {
      if (!EnumUtils.isValidEnum(CodeFacet.class, filtreDTO.getFacette())) {
        throw new BusinessException(
              "La facette " + filtreDTO.getFacette() + " n'existe pas dans code");
      }
      return CodeFacet.valueOf(filtreDTO.getFacette());
  }

}
