package fr.gouv.lf.engine.factory.search;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Interface des factories de recherche.
 *
 * @author gsimonet
 *
 * @param <S>
 *           searchRequest : request de l'api
 * @param <R>
 *           searchResult : enregistrement formatté
 * @param <T>
 *           searchResponse : retour de l'api
 */
public interface ISearchFactory<R extends SearchResult, T extends SearchResponseDTO> {

  /**
   * Construit le résultat de la recherche à partir de la réponse Elasticsearch
   *
   * @param response
   * @return
   */
  public T transform(ResponseBody<?> response);

  public T transform(ResponseBody<?> response, LinkedHashMap<String, List<String>> cachedFacets);

  /**
   * Construit le résultat de la recherche à partir des réponses multiples d'ElasticSearch
   * (plusieurs requêtes pour augmenter le performances)
   */
  public T transform(SearchResponse<?> firstResponse,
        Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses2, long totalHits);

  /**
   * Construit le résultat de la recherche à partir des réponses multiples d'ElasticSearch
   * (plusieurs requêtes pour augmenter le performances)
   */
  public T transform(SearchResponse<?> firstResponse,
                     Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses2, long totalHits,
                     LinkedHashMap<String, List<String>> cachedFacets);

  /**
   * Construit un élément du résultatu à partir de d'un élément de la réponse Elasticsearch
   *
   * @param sh
   * @return
   */
  public R transformResult(Hit<?> sh);

  /**
   * Construit les aggregations / facettes à partir de la réponse Elasticsearch
   *
   * @param agg
   * @return
   */
  public List<Facet> transformFacet(String key, Aggregate agg);

  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets);

  /**
   * Transforme un ensemble de réponses ES pour le même document depuis plusieurs index en résultat
   */
  public SearchResult transformResult(Hit<?> sh,
        Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits);

}
