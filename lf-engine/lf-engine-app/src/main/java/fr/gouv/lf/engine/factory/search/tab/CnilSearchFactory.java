package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.Map.Entry;

/**
 * Classe de factory utilisee pour transformer la reponse ElasticSearch afin de
 * la retourner a la partie lf-www.
 *
 * @author Sopra-Steria.
 */
public class CnilSearchFactory extends SearchTabFactory {

  private CnilSearchFactory() {
    // Constructeur prive.
  }

  private static class CnilSearchFactoryHolder {
      private CnilSearchFactoryHolder() {
      }

      private static final CnilSearchFactory instance = new CnilSearchFactory();
  }

  public static CnilSearchFactory getInstance() {
      return CnilSearchFactoryHolder.instance;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (agg.isSterms()) {
      CnilFacet facet = CnilFacet.getFacetFromName(key);
          Facet convertedFacet = createFacetWithAllValues(agg, facet);
          if (convertedFacet != null) {
            facets.add(transformFacetLabel(convertedFacet, key));
          }
        }
    return facets;
  }

  private Facet transformFacetLabel(Facet facet, String nameAgg) {
    Map<String, Integer> updatedValues = new LinkedHashMap<>();
    Map<String, Integer> extractedValues = facet.getValues();
    if(!extractedValues.isEmpty()) {
      if(CnilFacet.TYPE.getName().equals(nameAgg)) {
        for(Entry<String, Integer> entry : extractedValues.entrySet()) {
          if("decision".equalsIgnoreCase(entry.getKey())) {
            updatedValues.put("Décision", entry.getValue());
          } else if("deliberation".equalsIgnoreCase(entry.getKey())) {
            updatedValues.put("Délibération", entry.getValue());
          }
        }
        facet.getValues().clear();
        facet.setValues(updatedValues);
      }
    } else if(CnilFacet.NATURE_DELIB.getName().equals(nameAgg)) {
      facet.getValues().clear();
      facet.setValues(new TreeMap<>(extractedValues));
    }
    return facet;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
      return new ArrayList<>();
  }

  @Override
  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result = ResponseTransformer.transformText(sh);
    Map<String, List<String>> hf = sh.highlight();

    if (!MapUtils.isEmpty(hf)) {
      completeSearchResult(result, hf);
      addPertinentExtract(result, getPertinentExtract(hf));
    }
    return result;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
      SearchResult result = ResponseTransformer.transformText(sh, filteredResponses, totalHits);
      Map<String, List<String>> hf = sh.highlight();
      if(!MapUtils.isEmpty(hf)) {
        completeSearchResult(result, hf);
        addPertinentExtract(result, getPertinentExtract(hf));
      }
      return result;
  }

  /**
   * Methode permettant de completer le resultat de la recherche avec les champs surlignes.
   *
   * @param result Resultat de la recherche.
   * @param hf Map contenant les champs surlignes.
   */
  private void completeSearchResult(SearchResult result, Map<String, List<String>> hf) {
    String highlightedNor = getHighlightedField(hf, EsField.NOR.getEsFieldName());
    if (StringUtils.isNotEmpty(highlightedNor)) {
      result.setNor(highlightedNor);
    }
    String highlightedNumeroDelib = getHighlightedField(hf, EsField.NUM.getEsFieldName());
    if (StringUtils.isNotEmpty(highlightedNumeroDelib)) {
      result.setNum(highlightedNumeroDelib);
    }
  }

  /**
   * Methode permettant de recuperer un champ a surligner.
   *
   * @param hf Map contenant les champs disposant des balises <mark></mark>
   * @param targetField Champ cible pour extraction de la map.
   * @return Le champ suligne extrait et calcule.
   */
  private String getHighlightedField(Map<String, List<String>> hf, String targetField) {
    if (StringUtils.isNotEmpty(targetField) && !MapUtils.isEmpty(hf)) {
      List<String> highlightedField = hf.get(targetField);
      if (highlightedField != null && !highlightedField.isEmpty()) {
        return ResponseTransformer.computeMarkHighlight(highlightedField.getFirst());
      }
    }
    return null;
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
