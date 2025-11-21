package fr.gouv.lf.commons.es.context;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import fr.gouv.lf.commons.es.config.IClusterKey;
import org.elasticsearch.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Classe abstraite pour un contexte Elastic. Cette classe abstraite permet aux sous-classes
 * d'uniquement gérer l'initialisation des mappeurs et des clients.
 *
 * Cette implémentation est thread-safe.
 *
 * @author gsimonet
 */
public abstract class AbstractEsContext implements EsContext, AutoCloseable {

  private static final Logger logger = LoggerFactory.getLogger(AbstractEsContext.class);

  /**
   * <code>true</code> si le contexte est initialisé, <code>false</code> sinon.
   */
  private boolean initialized;

  protected RestClient lowReadLevelClient;
  protected RestClient lowWriteLevelClient;
  protected ElasticsearchClient writeClient;
  protected ElasticsearchClient readClient;

  private final Object lock = new Object();

  /**
   * Renvoie le transport client initialisé pour le cluster demandé. Est appelée une seule fois par
   * cluster et par session. L'appelant devient propriétaire du client et devra fermer ce dernier
   * après usage. L'aspect thread-safe est garanti par la classe parente.
   *
   * @param cluster
   *           Cluster
   * @return Transport client initialisé
   * @throws IllegalArgumentException
   *            Levée si le cluster n'est pas connu
   */

  protected abstract ElasticsearchClient createWriteClient(IClusterKey cluster);

  protected abstract ElasticsearchClient createReadClient(IClusterKey cluster);

  protected abstract RestClient createReadLowLevelClient(IClusterKey cluster);

  protected abstract RestClient createWriteLowLevelClient(IClusterKey cluster);

  /**
   * Appelée à l'initialisation de la session.
   */
  protected abstract void onInit();

  /**
   * Appelée à la fermeture de la session.
   */
  protected abstract void onClose();

  @Override
  public synchronized void init() {
      if (initialized) {
        throw new IllegalStateException("Contexte ES déjà initialisé");
      }

      onInit();

      initialized = true;
  }

  @Override
  public boolean isInitialized() {
      return initialized;
  }


  /**
   * Ferme le contexte ainsi que les ressources associées.
   *
   * @throws IOException
   */
  @Override
  public synchronized void close() throws IOException {
      if (!initialized) {
        throw new IllegalStateException("Contexte ES non initialisé");
      }

      onClose();

      try {
    	  readClient.close();
    	  writeClient.close();
    	  lowReadLevelClient.close();
    	  lowWriteLevelClient.close();
      } catch (IOException e1) {
        logger.error("Impossible de fermer la connexion au cluster", e1);
      }

      readClient = null;
      writeClient = null;
      lowReadLevelClient = null;
      lowWriteLevelClient = null;

      initialized = false;
  }

 @Override
 public ElasticsearchClient getWriteClient(IClusterKey cluster) {
	  synchronized (lock) {
	      if (writeClient == null) {
	        initWriteClient(cluster);
	      }
	      return writeClient;
	  }
 }

 private synchronized void initWriteClient(IClusterKey cluster) {
     if (writeClient == null) {
       writeClient = createWriteClient(cluster);
     }
 }

 @Override
 public ElasticsearchClient getReadClient(IClusterKey cluster) {
	  synchronized (lock) {
	      if (readClient == null) {
	        initReadClient(cluster);
	      }
	      return readClient;
	  }
 }

 private synchronized void initReadClient(IClusterKey cluster) {
     if (readClient == null) {
   	  readClient = createReadClient(cluster);
     }
 }

 @Override
 public RestClient getReadLowLevelClient(IClusterKey cluster) {
	  synchronized (lock) {
	      if (lowReadLevelClient == null) {
	        initReadLowLevelClient(cluster);
	      }
	      return lowReadLevelClient;
	  }
 }

 private synchronized void initReadLowLevelClient(IClusterKey cluster) {
     if (lowReadLevelClient == null) {
   	  lowReadLevelClient = createReadLowLevelClient(cluster);
     }
 }

 @Override
 public RestClient getWriteLowLevelClient(IClusterKey cluster) {
	  synchronized (lock) {
	      if (lowWriteLevelClient == null) {
	        initWriteLowLevelClient(cluster);
	      }
	      return lowWriteLevelClient;
	  }
 }

 private synchronized void initWriteLowLevelClient(IClusterKey cluster) {
     if (lowWriteLevelClient == null) {
   	  lowWriteLevelClient = createWriteLowLevelClient(cluster);
     }
 }


}
