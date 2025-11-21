package fr.gouv.lf.search.builder.loda;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.google.common.collect.Lists;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.EnumsUtils;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LodaStateFilterBuilder extends DefaultFilterBuilder {

  private List<ChampDTO> champs;

  public LodaStateFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public FilterBuilder withFilter(FiltreDTO filtreDTO, List<ChampDTO> champs) {
    this.filtreDTO = filtreDTO;
    this.champs = champs;
    return this;
  }

  @Override
  public Query buildESFilterRequest() {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet();
    switch (facette) {
      case ARTICLE_LEGAL_STATUS:
        if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
          boolQueryBuilder.must(
            QueryBuilderUtils.buildShouldMatchesAllWordsQuery(
                filtreDTO.getValeurs().toArray(new String[0]),
                EsField.ARTICLES_ETAT_SEARCH.getEsFieldName())
          );
        }
        break;
      case NATURE:
      case TEXT_NATURE:
        boolQueryBuilder.must(QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
          EsField.TEXT_TITLES_NATURE_SEARCH.getEsFieldName(), filtreDTO.getValeurs(), Operator.And));
        break;
      case TEXT_LEGAL_STATUS:
        boolQueryBuilder.must(QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
          EsField.TEXT_TITLES_ETAT_SEARCH.getEsFieldName(), filtreDTO.getValeurs(), Operator.And));
        break;
      case TEXT_DATE_SIGNATURE:
        boolQueryBuilder.must(
          QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "textTitlesDateTexte"));
        break;
      case TEXT_DATE_PUBLICATION:
        boolQueryBuilder.must(
          QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), "textTitlesDatePubli"));
        break;

      case NUM_ARTICLE:
        boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
          EsField.ARTICLES_NUM.getEsFieldName()));
        break;
      default:
        break;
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
    if (!EnumUtils.isValidEnum(LawDecreeFacet.class, filtreDTO.getFacette())) {
      throw new BusinessException(
        "La facette " + filtreDTO.getFacette() + " n'existe pas dans legi");
    }
    return LawDecreeFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public ChampDTO addPreciseSearchFilters() {
    LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet();
    ChampDTO preciseSearch;

    if (filtreDTO.getValeurs() != null && !filtreDTO.getValeurs().isEmpty()) {
      CritereDTO critere = new CritereDTO();

      critere.setOperateur(Operateur.ET);
      critere.setTypeRecherche(TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP);
      critere.setValeur(filtreDTO.getValeurs().getFirst());

      switch (facette) {
        case NUM_TEXTE:
          preciseSearch = new ChampDTO();
          preciseSearch.setOperateur(Operateur.ET);
          preciseSearch.setTypeChamp(TargetType.NUM);
          preciseSearch.setCriteres(Lists.newArrayList(critere));
          break;
        case NOR:
          preciseSearch = new ChampDTO();
          preciseSearch.setOperateur(Operateur.ET);
          preciseSearch.setTypeChamp(TargetType.NOR);
          preciseSearch.setCriteres(Lists.newArrayList(critere));
          break;
        case ADVANCED_TEXTE_ID:
          preciseSearch = new ChampDTO();
          preciseSearch.setOperateur(Operateur.ET);
          preciseSearch.setTypeChamp(TargetType.ADVANCED_TEXTE_ID);
          preciseSearch.setCriteres(Lists.newArrayList(critere));
          break;
        default:
          preciseSearch = null;
          break;
      }
    } else {
      preciseSearch = null;
    }
    return preciseSearch;
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    if (ResultConfiguration.ARTICLES_LEGI.equals(config)) {
      return buildArticlesFilterRequest(config);
    } else if (ResultConfiguration.LEGI.equals(config) || ResultConfiguration.LEGI_HIGHLIGHT.equals(
      config)) {
      return null;
    } else {
      throw new IllegalArgumentException("Cette configuration n'est pas gérée");
    }
  }

  private Query buildArticlesFilterRequest(ResultConfiguration config) {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet();
    String facetFieldValue = "";
    if (config.getFieldFromFacet(facette) != null) {
      facetFieldValue = config.getFieldFromFacet(facette).getEsFieldName();
    }
    if (LawDecreeFacet.ARTICLE_LEGAL_STATUS.equals(facette) && CollectionUtils.isNotEmpty(
      filtreDTO.getValeurs())) {
      boolQueryBuilder.must(QueryBuilderUtils.buildShouldMatchesAllWordsQuery(
        filtreDTO.getValeurs().toArray(new String[0]), facetFieldValue));
    } else if (LawDecreeFacet.NUM_ARTICLE.equals(facette)) {
      boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
        EsField.NUM.getEsFieldName()));
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    // Vérification qu'on est sur les contenus des articles et qu'on a des champs de recherche
    if (NestedField.ARTICLES.equals(config.getNestedField()) && CollectionUtils.isNotEmpty(champs)) {
      return buildArticlesNestedFilterRequest();
    } else if (NestedField.TEXTESTITLES.equals(config.getNestedField())) {
      return buildTextesTitlesFilterRequest();
    }
    return null;
  }

  private Query buildTextesTitlesFilterRequest() {
    return BoolQuery.of(bq -> bq
      .must(
        QueryBuilderUtils.shouldMultiTerm(EsField.TEXT_TITLE_NATURE.getEsFieldName(), fondConfiguration.getNatures())
      )
    )._toQuery();
  }

  private Query buildArticlesNestedFilterRequest() {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();

    LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet();
    if (LawDecreeFacet.ARTICLE_LEGAL_STATUS.equals(facette) && CollectionUtils.isNotEmpty(
      filtreDTO.getValeurs())) {
      boolQueryBuilder.must(QueryBuilderUtils.buildShouldMatchesAllWordsQuery(
        filtreDTO.getValeurs().toArray(new String[0]),
        EsField.ARTICLES_ETAT_NESTED.getEsFieldName()));
    } else if (LawDecreeFacet.NUM_ARTICLE.equals(facette)) {
      boolQueryBuilder.must(QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
        EsField.ARTICLE_NUM.getEsFieldName()));
    }

    // On vérifie qu'on a une clause pour justifier la création du requête nested
    if (boolQueryBuilder.hasClauses()) {
      Map<String, Float> fields = new HashMap<>();
      fields.put(EsField.ARTICLES_TEXTE_NESTED.getEsFieldName(),
        EsField.ARTICLES_TEXTE_NESTED.getWeight());

      // Génère les requêtes sur les champs
      for (ChampDTO champ : champs) {
        boolQueryBuilder.must(
          QueryBuilderUtils.buildAllWordsQuery(champ.getCriteres().getFirst(), fields,
            EnumsUtils.convertOperator(champ.getOperateur()), null).build()._toQuery());
      }
    }

    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }
}
