package fr.gouv.lf.commons.es.context;

import java.io.Closeable;

import org.elasticsearch.client.RestClient;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import fr.gouv.lf.commons.es.config.IClusterKey;

/**
 * Contexte Elastic. Ce type de contexte contient toute la configuration nécessaire à la librairie
 * pour communiquer avec une instance d'ElasticSearch. Les implémentations sont libres d'autoriser
 * ou non les clusters <code>null</code>.
 * <p>
 * Il est nécessaire d'initialiser un contexte avant utilisation, et de le fermer après usage
 * (session). Le contexte est propriétaire des clients qu'il renvoie : les appelant ne doivent pas
 * fermer les clients.
 *
 * @author gsimonet
 */
public interface EsContext extends Closeable {

  /**
   * Initialise le contexte.
   */
  void init();
  
  boolean isInitialized();

  ElasticsearchClient getWriteClient(IClusterKey cluster);
  
  ElasticsearchClient getReadClient(IClusterKey clusterKey);
  
  RestClient getReadLowLevelClient(IClusterKey clusterKey);
  
  RestClient getWriteLowLevelClient(IClusterKey cluster);

}
