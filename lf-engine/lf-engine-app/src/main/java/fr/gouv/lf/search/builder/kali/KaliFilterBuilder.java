package fr.gouv.lf.search.builder.kali;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.google.common.collect.Lists;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.fond.kali.KaliAllFondConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;

import java.util.Set;
import java.util.stream.Collectors;

public class KaliFilterBuilder extends DefaultFilterBuilder {

  public KaliFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
    KaliFacet kaliFacet = (KaliFacet) convertFiltreToFacet();
    switch (kaliFacet) {
      case ACTIVITE:
      case ARTICLE_LEGAL_STATUS:
      case ARTICLE_QUESTION_USUELLE:
      case TEXTE_BASE:
      case LEGAL_STATUS:

        if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
          return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
            kaliFacet.getField());
        }
        break;

      case IDCC:
      case NOR:
      case ADVANCED_TEXTE_ID:
        if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
          return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
            kaliFacet.getField());
        }
        break;
      case NUMERO_BO:
      case CODE_NAF_OU_APE:
      case NOM_CODE_CITE:
      case NATURE_TEXTE_CITE:
      case IDCONTENEUR:
        if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
          return QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(kaliFacet.getField(),
            filtreDTO.getValeurs(), Operator.And);
        }
        break;
      case DATE_SIGNATURE:
      case DATE_PUBLICATION:
      case DATE_PUBLI_TEXTE_CITE:
        if (filtreDTO.getDates() != null) {
          return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), kaliFacet.getField());
        }
        break;
      case ARTICLE_NUMERO:
        return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), "articlesNum");
      default:
        break;

    }
    return null;
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    if (ResultConfiguration.ARTICLES_KALI.equals(config)) {
      KaliFacet facette = (KaliFacet) convertFiltreToFacet();
      if (facette != null) {
        String facetFieldValue = "";
        if (config.getFieldFromFacet(facette) != null) {
          facetFieldValue = config.getFieldFromFacet(facette).getEsFieldName();
        }
        switch (facette) {
          case ARTICLE_LEGAL_STATUS:
          case ARTICLE_QUESTION_USUELLE:
            if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
              return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
                facetFieldValue);
            }
            break;
          case NOM_CODE_CITE:
            if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
              BoolQuery.Builder mustQuery = new BoolQuery.Builder();

              mustQuery.must(
                QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
                  facetFieldValue,
                  filtreDTO.getValeurs(),
                  Operator.And)
              );
              return mustQuery.build()._toQuery();
            }
            break;
          case NUM_ARTICLE_CODE_CITE:
            if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
              BoolQuery.Builder mustQuery = new BoolQuery.Builder();

              mustQuery.must(QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
                facetFieldValue, filtreDTO.getValeurs(), Operator.And));
              mustQuery.must(QueryBuilderUtils.buildTermsCriteria(Lists.newArrayList("CODE"),
                EsField.LIENCITATION_NATURE.getEsFieldName()));
              return mustQuery.build()._toQuery();
            }
            break;
          case ARTICLE_NUMERO:
          case NUM_TEXTE_CITE:
          case NATURE_TEXTE_CITE:
            if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
              return QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(facetFieldValue,
                filtreDTO.getValeurs(), Operator.And);
            }
            break;
          case DATE_PUBLI_TEXTE_CITE:
            if (filtreDTO.getDates() != null) {
              return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), facette.getField());
            }
            break;
          default:
            break;
        }
      }
    }
    return null;
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    if (NestedField.ARTICLES.equals(config.getNestedField())) {
      KaliFacet facette = (KaliFacet) convertFiltreToFacet();
      switch (facette) {
        case ARTICLE_LEGAL_STATUS:
          if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), "articles.etat");
          }
          break;
        case ARTICLE_NUMERO:
          if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
              "articles.num");
          }
          break;
        case ARTICLE_QUESTION_USUELLE:
          if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
              "articles.calipsos");
          }
          break;
        case DATE_PUBLI_TEXTE_CITE:
          if (filtreDTO.getDates() != null) {
            return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(),
              "articles.lienTexteCitations.datePubli");
          }
          break;
        case NUM_ARTICLE_CODE_CITE:
          if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            return QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
              "articles.lienCodeCitations.articleNum", filtreDTO.getValeurs(), Operator.And);
          }
          break;
        case NUM_TEXTE_CITE:
          if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            return QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
              "articles.lienTexteCitations.numTexte", filtreDTO.getValeurs(), Operator.And);
          }
          break;
        case NOM_CODE_CITE:
          if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            return QueryBuilderUtils.buildSimpleQueryStringCriteria(
              filtreDTO.getValeurs().stream().map(v -> "\"" + v + "\"").collect(Collectors.toList()),
              "articles.lienCitations.textTitle.search", Operator.And);
          }
          break;
        case NATURE_TEXTE_CITE:
          if (CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(),
              "articles.lienTexteCitations.natureText");
          }
          break;
        default:
          break;
      }
    }
    return null;
  }

  @Override
  public EnumFacet convertFiltreToFacet() {
    if ("FOND".equals(filtreDTO.getFacette())) {
      return null;
    } else if (!EnumUtils.isValidEnum(KaliFacet.class, filtreDTO.getFacette())) {
      throw EngineSearchException.createExceptionForFacetNotExists(filtreDTO.getFacette(),
        "kali");
    }
    return KaliFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public ChampDTO addPreciseSearchFilters() {
    // NOP
    return null;
  }

  @Override
  public Set<Query> buildStandardFilters() {
    Set<Query> filters = super.buildStandardFilters();
    filters.add(BoolQuery.of(bq -> bq.mustNot(QueryBuilderUtils
      .buildTermsCriteria(Lists.newArrayList("TEXTE_EXTENSION"), "typeTexte")))._toQuery());

    if (this.fondConfiguration instanceof KaliAllFondConfiguration) {
      filters.add(BoolQuery.of(bq -> bq
        .must(QueryBuilderUtils.buildTermsCriteria(Lists.newArrayList(
          EtatJuridique.VIGUEUR.toString(), EtatJuridique.VIGUEUR_ETEN.toString(),
          EtatJuridique.VIGUEUR_NON_ETEN.toString()), "etat")))._toQuery());
    }

    return filters;
  }

}
