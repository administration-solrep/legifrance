package fr.gouv.lf.engine.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import fr.gouv.lf.commons.es.context.DefaultEsContext;
import fr.gouv.lf.commons.es.impl.binary.EsServiceGeneral;
import fr.gouv.lf.commons.impl.enums.EsClusterEnum;

public abstract class ElasticService {

  private static final Logger logger = LoggerFactory.getLogger(ElasticService.class);

  @Value("${elasticsearch.scheme}")
  protected String scheme;

  @Value("${elasticsearch.hosts}")
  protected String[] hosts;

  /*[ALM-1902]*/
  /*Besoin de le parser en int suite à la montée de version de Spring-framework en 5.3.18*/
  @Value("#{T(Integer).parseInt('${elasticsearch.http.port}')}")
  private int httpPort;

  @Value("${engine.elasticsearch.proxy:not_defined}")
  private String proxy;

  @Value("${nifi.hosts}")
  protected String[] nifiHosts;

  @Value("${nifi.port}")
  protected int nifiPort;

  @Value("${nifi.scheme}")
  protected String nifiScheme;

  @Value("${elasticsearch.client.nbthreads:25}")
  protected int clientThreads;

  @Value("${elasticsearch.read.client.maxConnTotal:100}")
  protected int maxConnTotal;

  @Value("${elasticsearch.read.client.maxConnPerRoute:100}")
  protected int maxConnPerRoute;

  protected boolean init = false;

  protected EsServiceGeneral serviceGeneral;

  @PostConstruct
  public synchronized void init() {
    if (!init) {
      logger.debug("Init elasticservice avec {} threads, le maxConnTotal : {} et le maxConnPerRoute :{}", clientThreads, maxConnTotal, maxConnPerRoute);

      // Configuration du contexte par défaut
      DefaultEsContext.instance().setNumberOfClientsThreads(clientThreads);
      // Perfs : surcharge des parametres de l'HttpAsyncBuilder, ou le maxConnTotal
      // et le maxConnPerRoute sont a 30 et 10 respectivement, par defaut.
      DefaultEsContext.instance().setMaxConnectNum(maxConnTotal);
      DefaultEsContext.instance().setMaxConnectPerRoute(maxConnPerRoute);

      DefaultEsContext.instance().createReadCluster(EsClusterEnum.LEGIFRANCE, scheme, httpPort, hosts);

      DefaultEsContext.instance().createWriteCluster(EsClusterEnum.LEGIFRANCE, nifiScheme, nifiPort, nifiHosts);
      DefaultEsContext.instance().setDefaultCluster(EsClusterEnum.LEGIFRANCE);

      serviceGeneral = new EsServiceGeneral();

      init = true;
    }
  }

  /**
   * Cette méthode ne devrait être utilisée que pour les tests d'intégration.
   * @param esScheme
   */
  public synchronized void initForTests(String[] hosts, int httpPort, String esScheme) {
    this.hosts = hosts;
    this.httpPort = httpPort;
    if (!init) {
      logger.debug("Init elasticservice");
      DefaultEsContext.instance().createReadCluster(EsClusterEnum.LEGIFRANCE, esScheme, httpPort, hosts);
      serviceGeneral = new EsServiceGeneral(DefaultEsContext.instance(), EsClusterEnum.LEGIFRANCE);
      init = true;
    }
  }

}
