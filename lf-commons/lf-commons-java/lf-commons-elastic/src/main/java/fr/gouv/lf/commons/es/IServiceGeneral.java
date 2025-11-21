package fr.gouv.lf.commons.es;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import fr.gouv.lf.commons.es.config.IIndex;

/**
 * Service d'indexation et de recherche de documents (ou objet) dans un moteur de recherche
 * ElasticSearch.
 *
 * @author gsimonet
 */
public interface IServiceGeneral<T> {

  long count(IIndex index, Query query);

  long count(IIndex[] indices, Query query);

  IndexResponse index(IIndex index, T obj);

  IndexResponse index(IIndex index, T obj, String id);

}
