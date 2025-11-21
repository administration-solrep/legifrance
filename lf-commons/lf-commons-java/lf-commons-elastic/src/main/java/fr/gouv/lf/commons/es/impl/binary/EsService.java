package fr.gouv.lf.commons.es.impl.binary;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.es.exception.EsCommunicationException;
import org.elasticsearch.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Arrays;

/**
 * Classe abstraite pour les services de base ElasticSearch.
 *
 * @author gsimonet
 *
 * @param <T>
 *           Type principal d'objets à gérer par le service
 */
public abstract class EsService<T> {

  private static final Logger logger = LoggerFactory.getLogger(EsService.class);

  protected abstract ElasticsearchClient getReadClient();
  protected abstract ElasticsearchClient getWriteClient();
  protected abstract RestClient getLowLevelClient();


  protected IndexResponse index(String index, T obj) {
      return index(index, obj, null);
  }

  protected IndexResponse index(String index, T obj, String id) {
      logger.debug("Demande d'indexation sur l'index {}", index);
      try {
        IndexResponse response = getWriteClient().index(ir -> ir.index(index)
        		.id(id)
        		.document(obj)
        		.refresh(Refresh.True) // Force le refresh pour que le document soit visible immédiatement
        		);

        logger.debug("Indexation réussie, l'identifiant du document est {}", response.id());
        return response;
      } catch (IOException e) {
        String message = String.format(EsCommunicationException.INDEX_ERROR, index);
        logger.error(message);
        throw new EsCommunicationException(message, e);
      }
  }

	protected CountResponse count(String[] indexes, Query query) {
		CountResponse response;
		try {
			response = getReadClient().count(r -> r.index(Arrays.asList(indexes)).query(query));
		} catch (IOException | ElasticsearchException e) {
			TechnicalException technicalException = new TechnicalException(
					"Problème technique lors de la requête de comptage", e);
			logger.error(technicalException.getMessage(), technicalException);
			throw technicalException;
		}
    return response;
	}

  protected SearchResponse<T> executeSearch(SearchRequest searchRequest, Class<T> clazz) {
      try {
        return getReadClient().search(searchRequest, clazz);
      } catch (IOException e) {
        TechnicalException technicalException = new TechnicalException(
              "Problème technique lors de la requête de recherche", e);
        logger.error(technicalException.getMessage(), technicalException);
        throw technicalException;
      }
  }

  protected ScrollResponse<T> executeScroll(ResponseBody<T> scrollResp, Class<T> clazz) {
      try {
    	return getReadClient().scroll(sr -> sr
    			.scrollId(scrollResp.scrollId())
    			.scroll(t -> t.time("60s")), clazz);
      } catch (IOException e) {
        TechnicalException technicalException = new TechnicalException(
              "Problème technique lors de la requête de scrolling", e);
        logger.error(technicalException.getMessage(), technicalException);
        throw technicalException;
      }
  }

  protected GetResponse<T> executeGet(GetRequest getRequest, Class<T> clazz) {
      try {
    	  return getReadClient().get(getRequest, clazz);
      } catch (IOException e) {
        TechnicalException technicalException = new TechnicalException(
              "Problème technique lors de la requête de consultation", e);
        logger.error(technicalException.getMessage(), technicalException);
        throw technicalException;
      }
  }


}
