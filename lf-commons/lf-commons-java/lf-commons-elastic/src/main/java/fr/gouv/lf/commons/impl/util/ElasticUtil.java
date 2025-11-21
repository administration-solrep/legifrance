package fr.gouv.lf.commons.impl.util;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

import org.elasticsearch.client.RestClient;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import fr.gouv.lf.commons.es.config.IClusterKey;
import fr.gouv.lf.commons.impl.enums.EsClientParamsEnum;
import fr.gouv.lf.commons.impl.enums.EsClusterEnum;

public class ElasticUtil {

  private static boolean init;

  private static boolean initLow;

  protected static ElasticsearchClient esClient;

  protected static RestClient lowLevelEsClient;

  private ElasticUtil() {
  }

  public static void initContext(String scheme, int port, Map<String, Integer> elasticWriteClientParams, String... hosts) {
    if (!init) {
      init(EsClusterEnum.LEGIFRANCE, scheme, port, elasticWriteClientParams, hosts);
    }
  }

  public static ElasticsearchClient getWriteClient(String scheme, int port, Map<String, Integer> elasticWriteClientParams, String... hosts) {
    if (!init) {
      init(EsClusterEnum.LEGIFRANCE, scheme, port, elasticWriteClientParams, hosts);
    }
    return esClient;
  }

  public static RestClient getLowLevelWriteClient(String scheme, int port, String... hosts) {
    if (!initLow) {
      initLow(EsClusterEnum.LEGIFRANCE, scheme, port, hosts);
    }
    return lowLevelEsClient;
  }

  /**
   * Initialise le client ElasticSearch
   *
   * @param clusterKey
   * @param scheme
   * @param port
   * @param elasticWriteClientParams
   * @param port
   * @param hosts
   * @throws IOException
   */
  protected static synchronized void init(IClusterKey clusterKey, String scheme, int port,
                                          Map<String, Integer> elasticWriteClientParams, String... hosts) {
    if (!init) {
      // Initialisation du contexte si non initialisé ailleurs
      if (!EsDilaContext.instance().isInit()) {
        // Gestion du context
        EsDilaContext.instance().init();
        EsDilaContext.instance().createWriteCluster(clusterKey, scheme, port, hosts);
        EsDilaContext.instance().setDefaultCluster(clusterKey);
        EsDilaContext.instance().setInit(true);

        if(Objects.nonNull(elasticWriteClientParams)){
          EsDilaContext.instance().setWriteMaxConnectNum(elasticWriteClientParams.get(EsClientParamsEnum.MAX_CONNECT_NUM.getName()).intValue());
          EsDilaContext.instance().setWriteMaxConnectPerRoute(elasticWriteClientParams.get(EsClientParamsEnum.MAX_CONNECT_PER_ROUTE.getName()).intValue());
          EsDilaContext.instance().setWriteElasticClientNbThreads(elasticWriteClientParams.get(EsClientParamsEnum.CLIENT_NB_THREADS.getName()).intValue());
          EsDilaContext.instance().setWriteConnectTimeout(elasticWriteClientParams.get(EsClientParamsEnum.CONNECT_TIMEOUT.getName()).intValue());
          EsDilaContext.instance().setWriteSocketTimeout(elasticWriteClientParams.get(EsClientParamsEnum.SOCKET_TIMEOUT.getName()).intValue());
        }
      }

      esClient = EsDilaContext.instance().getWriteClient(clusterKey);

      init = true;
    }

  }

  /**
   * Initialise le client ElasticSearch en mode lowlevel
   *
   * @param clusterKey
   * @param scheme
   * @param port
   * @param hosts
   * @throws IOException
   */
  protected static synchronized void initLow(IClusterKey clusterKey, String scheme, int port, String... hosts) {
    if (!initLow) {
      // Initialisation du contexte si non initialisé ailleurs
      if (!EsDilaContext.instance().isInit()) {
        // Gestion du context
        EsDilaContext.instance().init();
        EsDilaContext.instance().createWriteCluster(clusterKey, scheme, port, hosts);
        EsDilaContext.instance().setDefaultCluster(clusterKey);

        EsDilaContext.instance().setInit(true);
      }

      lowLevelEsClient = EsDilaContext.instance().getWriteLowLevelClient(clusterKey);
      initLow = true;
    }

  }
}
