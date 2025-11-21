package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.util.*;

public class KaliSearchFactory extends SearchTabFactory {

  /**
   * Constructeur privé
   */
  private KaliSearchFactory() {
    // NOP
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (agg.isSterms()) {
      KaliFacet facet = KaliFacet.getFacetFromName(key);
      Facet convertedFacet = createFacetWithAllValues(agg, facet);
      if (convertedFacet != null) {
        facets.add(convertedFacet);
      }
    }
    if (agg.isNested() && "nestedarticles".equals(key)) {
      Aggregate filterAgg = agg.nested().aggregations().get("filterarticles");
      if (filterAgg.isFilter()) {
        Aggregate subAgg = filterAgg.filter().aggregations()
          .get(KaliFacet.ARTICLE_LEGAL_STATUS.getName());
        Facet convertedFacet = createFacetWithAllValues(subAgg, KaliFacet.ARTICLE_LEGAL_STATUS);
        if (convertedFacet != null) {
          convertedFacet.setTotalElement(filterAgg.filter().docCount());
          facets.add(convertedFacet);
        }

      }
    }
    return facets;
  }

  private static class KaliSearchFactoryHolder {
    private KaliSearchFactoryHolder() {
      // NOP
    }

    private static final KaliSearchFactory instance = new KaliSearchFactory();
  }

  public static KaliSearchFactory getInstance() {
    return KaliSearchFactoryHolder.instance;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "Mots clés", EsField.MOTS_CLES_SEARCH, false);
    buildExtract(hf, lstExtract, "IDCC", EsField.CONTENEURS_NUMERO_SEARCH, false);
    if (lstExtract.stream()
      .noneMatch(searchExtract -> searchExtract.getSearchFieldName().equals("IDCC"))) {
      buildExtract(hf, lstExtract, "IDCC", EsField.CONTENEURS_NUMERO, false);
    }

    buildExtract(hf, lstExtract, "Code NAF ou APE", EsField.CODE_NAF_OU_APE, false);
    buildExtract(hf, lstExtract, "Numéro BO", EsField.NUMERO_BO_SEARCH, false);
    buildExtract(hf, lstExtract, "NOR", EsField.NOR_SEARCH, false);
    if (lstExtract.stream()
      .noneMatch(searchExtract -> searchExtract.getSearchFieldName().equals("NOR"))) {
      buildExtract(hf, lstExtract, "NOR", EsField.NOR, false);
    }

    return lstExtract;
  }

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse,
                                     Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses, long totalHits) {
    SearchResponseDTO searchResponse = super.transform(firstResponse, responses, totalHits);
    // Si on ne remonte qu'un seul texte, on passe en pagination par article
    if (searchResponse.getTotalResultNumber() == 1) {

      Optional<Map<ResultConfiguration, MultiSearchItem<?>>> response = responses.values().stream().findFirst();

      // Si des extraits pertinents sont présent dans les articles, on remplace le nombre de
      // résultat par le nombre d'articles trouvés.
      // Si pas d'extrait pertinents dans les articles, on garde la pagination à 1 pour conserver
      // l'affichage du texte remonté.
      if (response.isPresent() && response.get().containsKey(ResultConfiguration.ARTICLES_KALI)
        && response.get().get(ResultConfiguration.ARTICLES_KALI) != null
        && response.get().get(ResultConfiguration.ARTICLES_KALI).hits().total().value() > 0) {
        searchResponse.setTypePagination(TypePagination.ARTICLE);
        searchResponse.setTotalArticleResultNumber(
          response.get().get(ResultConfiguration.ARTICLES_KALI).hits().total().value());
      }
    }
    return searchResponse;

  }

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse, Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses2, long totalHits, LinkedHashMap<String, List<String>> cachedFacets) {
    return null;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets) {
    return null;
  }

}
