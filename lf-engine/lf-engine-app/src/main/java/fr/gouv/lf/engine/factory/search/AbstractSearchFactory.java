package fr.gouv.lf.engine.factory.search;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.FiltersBucket;
import co.elastic.clients.elasticsearch._types.aggregations.ReverseNestedAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchSection;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.Map.Entry;

import static fr.gouv.lf.search.fond.SearchGlobalConstant.REVERSE_AGGREGATION_NAME;

public abstract class AbstractSearchFactory implements ISearchFactory<SearchResult, SearchResponseDTO> {

  protected final String SUSPENSION_POINTS = "[...]";

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse,
                                     Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses, long totalHits) {
    SearchResponseDTO response = new SearchResponseDTO();
    List<SearchResult> results = new ArrayList<>();
    if (firstResponse.hits() != null && firstResponse.hits().hits() != null) {
      for (Hit<?> sh : firstResponse.hits().hits()) {
        String documentId = sh.id();
        Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses = responses.get(documentId);
        if (MapUtils.isNotEmpty(responses)) {
          results.add(transformResult(sh, filteredResponses, totalHits));
        } else {
          results.add(transformResult(sh));
        }
      }
    }

    // Additionne les temps d'exécution de toutes les réponses
    long tookTotal = responses.values().stream().map(Map::values) // Mapping des Search Response
      // de la sous-map
      .flatMap(Collection::stream) // Stream de toute les sous-réposnes
      .map(ResponseBody::took) // Mapping des réponses vers un temps d'exécution
      .reduce(0L, Math::addExact); // Reduce des temps d'exécution par addition
    tookTotal += firstResponse.took();

    response.setExecutionTime(tookTotal);
    response.setTotalResultNumber(firstResponse.hits().total().value());
    response.getResults().addAll(results);
    response.getFacets().addAll(getFacetsFromResponse(firstResponse));
    return response;
  }

  public SearchResponseDTO transform(SearchResponse<?> firstResponse,
                                     Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses, long totalHits,
                                     LinkedHashMap<String,List<String>> cachedFacets) {
    SearchResponseDTO response = new SearchResponseDTO();
    List<SearchResult> results = new ArrayList<>();
    if (firstResponse.hits() != null && firstResponse.hits().hits() != null) {
      for (Hit<?> sh : firstResponse.hits().hits()) {
        String documentId = sh.id();
        Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses = responses.get(documentId);
        if (MapUtils.isNotEmpty(responses)) {
          results.add(transformResult(sh, filteredResponses, totalHits));
        } else {
          results.add(transformResult(sh));
        }
      }
    }

    // Additionne les temps d'exécution de toutes les réponses
    long tookTotal = responses.values().stream().map(Map::values) // Mapping des Search Response
      // de la sous-map
      .flatMap(Collection::stream) // Stream de toute les sous-réposnes
      .map(ResponseBody::took) // Mapping des réponses vers un temps d'exécution
      .reduce(0L, Math::addExact); // Reduce des temps d'exécution par addition
    tookTotal += firstResponse.took();

    response.setExecutionTime(tookTotal);
    response.setTotalResultNumber(firstResponse.hits().total().value());
    response.getResults().addAll(results);
    response.getFacets().addAll(getFacetsFromResponse(firstResponse, cachedFacets));
    return response;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    return transformResult(sh);
  }

  private List<Facet> getFacetsFromResponse(ResponseBody<?> firstResponse) {
    List<Facet> facets = new ArrayList<>();
    if (firstResponse.aggregations() != null) {
      for (Entry<String, Aggregate> agg : firstResponse.aggregations().entrySet()) {
        List<Facet> facet = transformFacet(agg.getKey(), agg.getValue());
        if (facet != null) {
          facets.addAll(facet);
        }
      }
    }
    return facets;
  }

  private List<Facet> getFacetsFromResponse(ResponseBody<?> firstResponse, LinkedHashMap<String,List<String>> cachedFacets) {
    List<Facet> facets = new ArrayList<>();
    if (firstResponse.aggregations() != null) {
      for (Entry<String, Aggregate> agg : firstResponse.aggregations().entrySet()) {
        List<Facet> facet = transformFacet(agg.getKey(), agg.getValue(), cachedFacets);
        if (facet != null) {
          facets.addAll(facet);
        }
      }
    }
    return facets;
  }

  @Override
  public SearchResponseDTO transform(ResponseBody<?> esResponse) {
    SearchResponseDTO response = new SearchResponseDTO();
    List<SearchResult> results = new ArrayList<>();
    if (esResponse.hits() != null && esResponse.hits().hits() != null) {
      for (Hit<?> sh : esResponse.hits().hits()) {
        SearchResult result = transformResult(sh);
        results.add(result);
      }
    }

    response.setExecutionTime(esResponse.took());
    response.setTotalResultNumber(esResponse.hits().total().value());
    response.getResults().addAll(results);
    response.getFacets().addAll(getFacetsFromResponse(esResponse));

    return response;
  }

  @Override
  public SearchResponseDTO transform(ResponseBody<?> esResponse, LinkedHashMap<String,List<String>> cachedData) {
    SearchResponseDTO response = new SearchResponseDTO();
    List<SearchResult> results = new ArrayList<>();
    if (esResponse.hits() != null && esResponse.hits().hits() != null) {
      for (Hit<?> sh : esResponse.hits().hits()) {
        SearchResult result = transformResult(sh);
        results.add(result);
      }
    }

    response.setExecutionTime(esResponse.took());
    response.setTotalResultNumber(esResponse.hits().total().value());
    response.getResults().addAll(results);
    response.getFacets().addAll(getFacetsFromResponse(esResponse, cachedData));

    return response;
  }

  public static <T extends Enum<T>> Facet createFacet(Aggregate agg, String field,
                                                      Class<T> enumType) {

    Map<String, Integer> map = new TreeMap<>();
    if (enumType != null) {
      for (T ej : enumType.getEnumConstants()) {
        map.put(ej.name(), 0);
      }
    }

    if (agg.isSterms()) {
      for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
        addTermsBucketDocCountToMap(map, bucket);
      }
      Facet facet = new Facet();
      facet.setField(field);
      facet.setValues(map);
      return facet;
    }
    return null;
  }

  public static <T extends Enum<T>> Facet createFacetBasedOnEnumConstants(Aggregate agg,
                                                                          EnumFacet enumFacet, Class<T> enumType) {

    Map<String, Integer> map = new TreeMap<>();
    if (enumType != null) {
      for (T ej : enumType.getEnumConstants()) {
        map.put(ej.name(), 0);
      }
    }

    if (agg.isSterms()) {
      for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
        addTermsBucketDocCountToMap(map, bucket);
      }
      Facet facet = new Facet();
      facet.setField(enumFacet.getField());
      facet.setFacetElem(enumFacet.toString());
      facet.setValues(map);
      return facet;
    }
    return null;
  }

  public static Facet createStrictFacet(Aggregate agg, EnumFacet facetElem, EnumWithValue enumType) {

    Map<String, Integer> map = new TreeMap<>();

    if (agg.isSterms()) {

      if (enumType != null) {
        List<String> allValues = enumType.getAllValues();
        for (String term : allValues) {
          if (agg.sterms().buckets().isKeyed()) {
            if (agg.sterms().buckets().keyed().containsKey(term)) {
              map.put(term, (int) agg.sterms().buckets().keyed().get(term).docCount());
            } else {
              map.put(term, 0);
            }
          } else if (agg.sterms().buckets().isArray()) {
            Optional<StringTermsBucket> bucket = agg.sterms().buckets().array().stream()
              .filter(b -> term.equals(b.key().stringValue()))
              .findFirst();
            if (bucket.isPresent()) {
              map.put(term, (int) bucket.get().docCount());
            } else {
              map.put(term, 0);
            }
          }
        }

      }
      Facet facet = new Facet();
      facet.setFacetElem(facetElem.toString());
      facet.setField(facetElem.getField());
      facet.setValues(map);
      return facet;
    }

    return null;
  }

  public static Facet createFacetWithAllValues(Aggregate agg, EnumFacet facetElem) {

    Map<String, Integer> map = new TreeMap<>();

    if (agg.isSterms()) {

      for (StringTermsBucket term : agg.sterms().buckets().array()) {
        addTermsBucketDocCountToMap(map, term);

      }

      Facet facet = new Facet();
      facet.setFacetElem(facetElem.toString());
      facet.setField(facetElem.getField());
      facet.setValues(map);
      return facet;
    } else if (agg.isFilters()) {
      for (Entry<String, FiltersBucket> term : agg.filters().buckets().keyed().entrySet()) {
        addFiltersBucketDocCountToMap(map, term.getValue(), term.getKey());
      }

      Facet facet = new Facet();
      facet.setFacetElem(facetElem.toString());
      facet.setField(facetElem.getField());
      facet.setValues(map);
      return facet;
    }

    return null;
  }

  protected static <T extends Enum<T>> Facet createFacetForFieldLowercase(Aggregate agg,
                                                                          EnumFacet facetElem, Class<T> enumType) {

    Map<String, Integer> map = new TreeMap<>();
    if (enumType != null) {
      for (T ej : enumType.getEnumConstants()) {
        map.put(ej.name(), 0);
      }
    }

    if (agg.isSterms()) {
      for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
        addTermsBucketDocCountToMap(map, bucket, bucket.key().stringValue().toUpperCase());
      }
      Facet facet = new Facet();
      facet.setField(facetElem.getField());
      facet.setFacetElem(facetElem.toString());
      facet.setValues(map);
      return facet;
    }
    return null;
  }

  public static <T extends Enum<T>> Facet createFacetForFieldLowercase(Aggregate agg,
                                                                       EnumFacet facetElem,  List<String> listeFacet) {

    Map<String, Integer> map = new TreeMap<>();
    if (listeFacet!=null) {
      for (String ej : listeFacet) {
        map.put(ej, 0);
      }
    }

    if (agg.isSterms()) {
      for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
        addTermsBucketDocCountToMap(map, bucket, bucket.key().stringValue().toUpperCase());
      }
      Facet facet = new Facet();
      facet.setField(facetElem.getField());
      facet.setFacetElem(facetElem.toString());
      facet.setValues(map);
      return facet;
    }
    return null;
  }

  protected SearchExtract buildSimpleExtract(String fieldName, List<String> hfTexte,
                                             boolean withBracket) {

    if (hfTexte != null && !hfTexte.isEmpty()) {
      SearchExtract extract = new SearchExtract();
      extract.setSearchFieldName(fieldName);
      String hfTexteFragments = hfTexte.getFirst();
      if (fieldName.equals("NOR") || fieldName.equals("Numéro décision")) {
        hfTexteFragments = "<mark>" + hfTexte.getFirst().replace("<mark>", "").replace("</mark>", "").toUpperCase() + "</mark>";
      }
      String value = ResponseTransformer
        .computeMarkHighlight(hfTexteFragments);
      if (withBracket) {
        value = SUSPENSION_POINTS + value + SUSPENSION_POINTS;
      }
      extract.getValues().add(value);

      return extract;
    }

    return null;
  }

  protected static void addTermsBucketDocCountToMap(Map<String, Integer> map, StringTermsBucket bucket, String forcedKey) {
    String key = bucket.key().stringValue();
    if(StringUtils.isNotBlank(forcedKey)) {
      key = forcedKey;
    }
    if (bucket.aggregations() != null
      && bucket.aggregations().get(REVERSE_AGGREGATION_NAME) != null && bucket
      .aggregations().get(REVERSE_AGGREGATION_NAME).isReverseNested()) {
      ReverseNestedAggregate reverseNested = bucket.aggregations().get(REVERSE_AGGREGATION_NAME).reverseNested();
      map.put(key, (int) reverseNested.docCount());
    } else {
      map.put(key, (int) bucket.docCount());
    }
  }

  protected static void addFiltersBucketDocCountToMap(Map<String, Integer> map, FiltersBucket bucket, String key) {
    if (bucket.aggregations() != null
      && bucket.aggregations().get(REVERSE_AGGREGATION_NAME) != null && bucket
      .aggregations().get(REVERSE_AGGREGATION_NAME).isReverseNested()) {
      ReverseNestedAggregate reverseNested = bucket.aggregations().get(REVERSE_AGGREGATION_NAME).reverseNested();
      map.put(key, (int) reverseNested.docCount());
    } else {
      map.put(key, (int) bucket.docCount());
    }
  }

  protected static void addTermsBucketDocCountToMap(Map<String, Integer> map, StringTermsBucket bucket) {
    addTermsBucketDocCountToMap(map, bucket, null);
  }
  protected void buildExtract(Map<String, List<String>> hf, List<SearchExtract> lstExtract,
                              String extractKey, EsField field, boolean withBracket) {
    SearchExtract searchExtract = buildSimpleExtract(extractKey,
      hf.get(field.getEsFieldName()), withBracket);
    if (searchExtract != null) {
      lstExtract.add(searchExtract);
    }
  }

  protected Optional<String> mergeHighlightFieldFragmentsInString(List<String> highlightField) {
    String contenu = null;
    if (highlightField != null && CollectionUtils.isNotEmpty(highlightField)) {
      StringBuilder mergedString = new StringBuilder(SUSPENSION_POINTS);
      for (String fragment : highlightField) {
        mergedString.append(" ")
          .append(ResponseTransformer.computeMarkHighlight(fragment)).append(" ")
          .append(SUSPENSION_POINTS);
      }
      contenu = mergedString.toString();
    }
    return Optional.ofNullable(contenu);
  }

  /**
   * Ajoute les extraits pertinents NON RATTACHES A UNE SECTION au résultat courant.
   *
   * @param result
   *           résultat courant
   * @param lstExtract
   *           extraits pertinents NON RATTACHES A UNE SECTION
   */
  protected void addPertinentExtract(SearchResult result, List<SearchExtract> lstExtract) {
    if (!lstExtract.isEmpty()) {
      // Récupère la SearchSection sans id ou crée un instance si elle n'est pas présente
      // Nécessaire lors de l'ajout de la nouvelle section :
      // - sections est une instance de SET qui s'assure de l'unicité;
      // - la fonction Equals de SearchSection détermine que 2 objets sans identifiant sons
      // égaux;
      // - ajouter une searchSection sans id dans la liste de searchSections sections via la
      // fonction add() échoura sans déclencher d'erreur
      // --> d'où la nécessité de récupérer l'élément sans id pour le completer plutot que d'en
      // instancier un nouveau de manière systématique
      SearchSection section = result.getSections().stream().filter(s -> s.getId() == null)
        .findFirst().orElse(new SearchSection());
      section.getExtracts().addAll(lstExtract);
      result.getSections().add(section);
    }
  }


}
