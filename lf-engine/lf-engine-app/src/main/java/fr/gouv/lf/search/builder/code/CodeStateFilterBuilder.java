package fr.gouv.lf.search.builder.code;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.QueryParserUtil;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.fond.code.CodeStateConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CodeStateFilterBuilder extends DefaultFilterBuilder {

  private  RechercheSpecifiqueDTO recherche;

  public CodeStateFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public FilterBuilder withSpecificSearchDto (RechercheSpecifiqueDTO recherche) {
    this.recherche = recherche;
    return this;
  }

  @Override
  public Query buildESFilterRequest() {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    CodeFacet facette = (CodeFacet) convertFiltreToFacet();

    if (CodeFacet.ARTICLE_LEGAL_STATUS.equals(facette)
      && CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
      boolQueryBuilder.must(QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
        EsField.ARTICLES_ETAT.getEsFieldName()));
    }
    if (CodeFacet.TEXT_NOM_CODE.equals(facette)) {
      boolQueryBuilder.must(QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
        EsField.TEXT_TITLES_TITRE_LONG.getEsFieldName()));
    }
    if (CodeFacet.TEXT_LEGAL_STATUS.equals(facette)) {
      boolQueryBuilder.must(QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
        EsField.TEXT_TITLES_ETAT.getEsFieldName()));
    }
    if (CodeFacet.NUM_ARTICLE.equals(facette)) {
      String numArticleToSanitize = filtreDTO.getValeurs().getFirst();
      boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(
        QueryParserUtil.escapeSpecialCharacters(numArticleToSanitize, TargetType.NUM_ARTICLE),
        EsField.ARTICLES_NUM.getEsFieldName())
      );
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    CodeFacet facette = (CodeFacet) convertFiltreToFacet();
    EsField esField = config.getFieldFromFacet(facette);
    if (esField == null) {
      return null;
    }
    if (ResultConfiguration.ARTICLES_LEGI.equals(config)) {
      return buildArticlesFilterRequest(esField.getEsFieldName());
    } else if (ResultConfiguration.LEGI.equals(config)
      && config.getFieldFromFacet(facette) != null) {
      return buildLegiComputedFilterRequest(esField.getEsFieldName());
    }
    throw new IllegalArgumentException("Cette configuration n'est pas gérée");
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    if (NestedField.ARTICLES.equals(config.getNestedField())) {
      BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
      CodeFacet facette = (CodeFacet) convertFiltreToFacet();
      if (CodeFacet.NUM_ARTICLE.equals(facette)) {
        boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(
          QueryParserUtil.escapeSpecialCharacters(
            filtreDTO.getValeurs().getFirst(),
            TargetType.NUM_ARTICLE), "articles.num")
        );
      }
      return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
    }
    return null;
  }

  private Query buildLegiComputedFilterRequest(String facetFieldValue) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    CodeFacet facette = (CodeFacet) convertFiltreToFacet();
    if (CodeFacet.TEXT_NOM_CODE.equals(facette)) {
      boolQueryBuilder
        .must(QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facetFieldValue));
    }
    if (CodeFacet.TEXT_LEGAL_STATUS.equals(facette)) {
      boolQueryBuilder
        .must(QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facetFieldValue));
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  private Query buildArticlesFilterRequest(String facetFieldValue) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    CodeFacet facette = (CodeFacet) convertFiltreToFacet();

    if (CodeFacet.ARTICLE_LEGAL_STATUS.equals(facette)
      && CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
      boolQueryBuilder.must(QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facetFieldValue));
    } else if (CodeFacet.NUM_ARTICLE.equals(facette)) {
      String numArticleToSanitize = filtreDTO.getValeurs().getFirst();
      boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(
        QueryParserUtil.escapeSpecialCharacters(numArticleToSanitize, TargetType.NUM_ARTICLE),
        EsField.NUM.getEsFieldName())
      );
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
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
    if (!EnumUtils.isValidEnum(CodeFacet.class, filtreDTO.getFacette())) {
      throw new BusinessException(
        "La facette " + filtreDTO.getFacette() + " n'existe pas dans legi");
    }
    return CodeFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Set<Query> buildStandardFilters() {
    Set<Query> filters = super.buildStandardFilters();
    // [ALM-527] ajout de l'etat jurique des code
    if (this.fondConfiguration instanceof CodeStateConfiguration) {
      if (this.recherche != null && !this.recherche.getFiltres().isEmpty()) {
        List<String> etats = this.recherche.getFiltres().stream()
          .filter(filter -> CodeFacet.TEXT_LEGAL_STATUS.name().equalsIgnoreCase(filter.getFacette()))
          .flatMap(filter -> filter.getValeurs().stream()).collect(Collectors.toList());
        if (!etats.isEmpty()) {
          ImmutableSet<String> filteredStates = ImmutableSet.<String>builder().addAll(etats).build();
          if (!filteredStates.isEmpty()) {
            filters.add(QueryBuilderUtils.shouldMultiTerm(EsField.TEXT_TITLES_ETAT.getEsFieldName(),
              filteredStates));
          }
        }

        // Ajout du filtrage sur les noms de code si presents dans les
        // criteres de recherche saisis par l'utilisateur.
        FiltreDTO foundFilter = this.recherche.getFiltres()
          .stream()
          .filter(filter -> CodeFacet.TEXT_NOM_CODE.name().equals(filter.getFacette()))
          .findAny()
          .orElse(null);
        // Si un filtrage est fait sur un ou plusieurs noms de code,
        // ajout de multiTerm query pour faire ce filtrage.
        if (foundFilter != null && StringUtils.isNotEmpty(foundFilter.getFacette())
          && !foundFilter.getValeurs().isEmpty()) {
          filters.add(QueryBuilderUtils.shouldMultiTerm(EsField.TEXT_TITLES_TITRE_LONG.getEsFieldName(),
            foundFilter.getValeurs()));
        }
      }
    }
    return filters;
  }

}
