package fr.gouv.lf.commons.es.context;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import fr.gouv.lf.commons.es.config.CertificateAuthoritiesTypeEnum;
import fr.gouv.lf.commons.es.config.EsClusterConfig;
import fr.gouv.lf.commons.es.config.IClusterKey;
import fr.gouv.lf.commons.es.exception.UnhandledEsException;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.reactor.IOReactorConfig;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.ssl.TrustStrategy;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexte Elastic configurable programmatiquement, en provenance des versions précédentes de la
 * librairie. Ce type de contexte permet :
 * <ul>
 * <li>la notion de cluster par défaut ({@link #setDefaultCluster(IClusterKey)}, également
 * représenté par le cluster <code>null</code></li>
 * <li>la modification à la volée des définitions de clusters (via les méthodes de type
 * {@link #addCluster(EsClusterConfig)}</li>
 * </ul>
 *
 * @author gsimonet
 * @author legifrance
 */
public class ConfigurableEsContext extends AbstractEsContext {

  private static final Logger logger = LoggerFactory.getLogger(ConfigurableEsContext.class);

  private static final int ELASTIC_CLIENT_DEFAULT_NB_THREADS = 100;
  private static final int MAX_CONNECT_NUM = 100;
  private static final int MAX_CONNECT_PER_ROUTE = 100;
  private static final int CONNECT_TIMEOUT = 5000;
  private static final int SOCKET_TIMEOUT = 152000;
  private static final int MAX_RETRY_TIMEOUT = 151000;

  private EsClusterConfig writeClusterConfig;
  private EsClusterConfig readClusterConfig;

  private int elasticClientNbThreads = ELASTIC_CLIENT_DEFAULT_NB_THREADS;
  private int maxConnectNum = MAX_CONNECT_NUM;
  private int maxConnectPerRoute = MAX_CONNECT_PER_ROUTE;
  private int writeMaxConnectNum = MAX_CONNECT_NUM;
  private int writeMaxConnectPerRoute = MAX_CONNECT_PER_ROUTE;
  private int writeElasticClientNbThreads = ELASTIC_CLIENT_DEFAULT_NB_THREADS;
  private int writeConnectTimeout = CONNECT_TIMEOUT;
  private int writeSocketTimeout = SOCKET_TIMEOUT;
  private int writeMaxRetryTimeout = MAX_RETRY_TIMEOUT;


  /**
   * Cluster par défaut.
   */
  private IClusterKey defaultCluster;

  @Override
  protected void onInit() {
    reset();
  }

  @Override
  protected void onClose() {
    reset();
  }

  protected void reset() {
    defaultCluster = null;
  }


  public synchronized void createWriteCluster(IClusterKey clusterKey, String scheme, int port, String... hosts) {
    EsClusterConfig clusterConfig = new EsClusterConfig(clusterKey, scheme, port, hosts);
    createWriteCluster(clusterConfig);
  }

  public synchronized void createReadCluster(IClusterKey clusterKey, String scheme, int port, String... hosts) {
    EsClusterConfig clusterConfig = new EsClusterConfig(clusterKey, scheme, port, hosts);
    createReadCluster(clusterConfig);
  }

  public synchronized void createWriteCluster(EsClusterConfig clusterConfig) {
    writeClusterConfig = clusterConfig;
  }

  public synchronized void createReadCluster(EsClusterConfig clusterConfig) {
    readClusterConfig = clusterConfig;
  }

  /**
   * Modifie le cluster à utiliser par défaut.
   *
   * @param cluster Nouveau cluster par défaut
   */
  public synchronized void setDefaultCluster(IClusterKey cluster) {
    defaultCluster = cluster;
  }

  public void setNumberOfClientsThreads(int threads) {
    this.elasticClientNbThreads = threads;
  }


  @Override
  protected ElasticsearchClient createWriteClient(IClusterKey cluster) {
    RestClient restClient = createWriteLowLevelClient(cluster);

    ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());

    return new ElasticsearchClient(transport);
  }

  @Override
  protected ElasticsearchClient createReadClient(IClusterKey cluster) {
    RestClient restClient = createReadLowLevelClient(cluster);

    ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());

    return new ElasticsearchClient(transport);
  }

  @Override
  protected RestClient createReadLowLevelClient(IClusterKey cluster) {
    final IClusterKey effectiveCluster = cluster == null ? defaultCluster : cluster;
    logger.debug("Demande du client de lecture elasticsearch pour le cluster {}", effectiveCluster);
    RestClient client = lowReadLevelClient;

    if (client == null) {
      EsClusterConfig clusterConfiguration = readClusterConfig;
      if (clusterConfiguration == null) {
        throw new IllegalArgumentException("Cluster non connu '" + effectiveCluster + "'");
      }

      List<HttpHost> hosts = new ArrayList<>();
      for (String host : clusterConfiguration.getHosts()) {
        hosts.add(new HttpHost(host, clusterConfiguration.getPort(), clusterConfiguration.getScheme()));
      }

      final CredentialsProvider credentialsProvider;
      if (StringUtils.isNotEmpty(clusterConfiguration.getUser()) && StringUtils.isNotEmpty(clusterConfiguration.getPassword())) {
        credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(clusterConfiguration.getUser(), clusterConfiguration.getPassword()));
      } else {
        credentialsProvider = null;
      }

      RestClientBuilder clientBuilder = RestClient.builder(hosts.toArray(new HttpHost[hosts.size()]))
        .setHttpClientConfigCallback(httpClientBuilder -> {
          httpClientBuilder.setMaxConnTotal(maxConnectNum)
            .setMaxConnPerRoute(maxConnectPerRoute)
            .setDefaultIOReactorConfig(
              IOReactorConfig.custom()
                .setIoThreadCount(elasticClientNbThreads)
                .build());

          // Gestion de l'authentification
          if (credentialsProvider != null) {
            httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);

            SSLContext sslContext = null;
            if ("https".equals(clusterConfiguration.getScheme())) {
              sslContext = getSslContext(clusterConfiguration);
            }

            // Il n'y pas de SSL sans authentification
            if (sslContext != null) {
              httpClientBuilder.setSSLContext(sslContext);
            }

            // On souhaite désactiver la vérification du Hostname (certificat autosignés par ex)
            if (!clusterConfiguration.isValidateCertHostname()) {
              // NOSONAR
              httpClientBuilder.setSSLHostnameVerifier((String hostname, SSLSession session) -> true);
            }
          }

          return httpClientBuilder;
        });

      client = clientBuilder.build();

    }

    return client;
  }

  @Override
  protected RestClient createWriteLowLevelClient(IClusterKey cluster) {
    final IClusterKey effectiveCluster = cluster == null ? defaultCluster : cluster;
    logger.debug("Demande du client d'écriture elasticsearch pour le cluster {}", effectiveCluster);

    RestClient client = lowWriteLevelClient;

    if (client == null) {
      EsClusterConfig clusterConfiguration = writeClusterConfig;
      if (clusterConfiguration == null) {
        throw new IllegalArgumentException("Cluster non connu '" + effectiveCluster + "'");
      }

      List<HttpHost> hosts = new ArrayList<>();
      for (String host : clusterConfiguration.getHosts()) {
        hosts.add(new HttpHost(host, clusterConfiguration.getPort(), clusterConfiguration.getScheme()));
      }

      final CredentialsProvider credentialsProvider;
      if (StringUtils.isNotEmpty(clusterConfiguration.getUser()) && StringUtils.isNotEmpty(clusterConfiguration.getPassword())) {
        credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(clusterConfiguration.getUser(), clusterConfiguration.getPassword()));
      } else {
        credentialsProvider = null;
      }

      RestClientBuilder clientBuilder = RestClient.builder(hosts.toArray(new HttpHost[hosts.size()]))
        .setRequestConfigCallback(requestConfigBuilder -> requestConfigBuilder
          .setConnectTimeout(writeConnectTimeout)
          .setSocketTimeout(writeSocketTimeout))
        .setHttpClientConfigCallback(httpClientBuilder -> {
          httpClientBuilder.setMaxConnTotal(writeMaxConnectNum)
            .setMaxConnPerRoute(writeMaxConnectPerRoute)
            .setDefaultIOReactorConfig(IOReactorConfig.custom().setIoThreadCount(writeElasticClientNbThreads).build());

          // Gestion de l'authentification
          if (credentialsProvider != null) {

            httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);

            SSLContext sslContext = null;
            if ("https".equals(clusterConfiguration.getScheme())) {
              sslContext = getSslContext(clusterConfiguration);
            }

            // Il n'y pas de SSL sans authentification
            if (sslContext != null) {
              httpClientBuilder.setSSLContext(sslContext);
            }

            // On souhaite désactiver la vérification du Hostname (certificat autosigné par ex)
            if (!clusterConfiguration.isValidateCertHostname()) {
              // NOSONAR
              httpClientBuilder.setSSLHostnameVerifier((String hostname, SSLSession session) -> true);
            }
          }

          return httpClientBuilder;
        });

      client = clientBuilder.build();

    }

    return client;
  }

  public void setMaxConnectNum(int maxConnectNum) {
    this.maxConnectNum = maxConnectNum;
  }

  public void setMaxConnectPerRoute(int maxConnectPerRoute) {
    this.maxConnectPerRoute = maxConnectPerRoute;
  }

  public void setWriteMaxConnectNum(int writeMaxConnectNum) {
    this.writeMaxConnectNum = writeMaxConnectNum;
  }

  public void setWriteMaxConnectPerRoute(int writeMaxConnectPerRoute) {
    this.writeMaxConnectPerRoute = writeMaxConnectPerRoute;
  }

  public void setWriteElasticClientNbThreads(int writeElasticClientNbThreads) {
    this.writeElasticClientNbThreads = writeElasticClientNbThreads;
  }

  public void setWriteConnectTimeout(int writeConnectTimeout) {
    this.writeConnectTimeout = writeConnectTimeout;
  }

  public void setWriteSocketTimeout(int writeSocketTimeout) {
    this.writeSocketTimeout = writeSocketTimeout;
  }

  public void setWriteMaxRetryTimeout(int writeMaxRetryTimeout) {
    this.writeMaxRetryTimeout = writeMaxRetryTimeout;
  }

  private SSLContext getSslContext(EsClusterConfig clusterConfiguration) {
    try {
      SSLContextBuilder sslBuilder = null;

      if (clusterConfiguration.isTrustAllCerts()) {
        // On ne souhaite pas vérifier le certificat du cluster (autosigné ou pas de CA local)
        TrustStrategy acceptingTrustStrategy = (X509Certificate[] chain, String authType) -> true;
        sslBuilder = SSLContexts.custom().loadTrustMaterial(null, acceptingTrustStrategy);
      } else if (CertificateAuthoritiesTypeEnum.PKCS12.equals(clusterConfiguration.getCaType())) {
        // Utilisation du truststore en paramètre
        Path trustStorePath = Paths.get(clusterConfiguration.getCaPath());
        KeyStore truststore = KeyStore.getInstance(CertificateAuthoritiesTypeEnum.PKCS12.getType());
        try (InputStream is = Files.newInputStream(trustStorePath)) {
          truststore.load(
            is,
            StringUtils.isNotEmpty(clusterConfiguration.getCaPassword()) ? clusterConfiguration.getCaPassword().toCharArray() : null);
        }
        sslBuilder = SSLContexts.custom().loadTrustMaterial(truststore, null);
      } else if (CertificateAuthoritiesTypeEnum.PEM.equals(clusterConfiguration.getCaType())) {
        // Création d'un truststore en mémoire avec le CA dedans
        Path caCertificatePath = Paths.get(clusterConfiguration.getCaPath());
        CertificateFactory factory = CertificateFactory.getInstance(CertificateAuthoritiesTypeEnum.PEM.getType());
        Certificate trustedCa;
        try (InputStream is = Files.newInputStream(caCertificatePath)) {
          trustedCa = factory.generateCertificate(is);
        }
        KeyStore trustStore = KeyStore.getInstance(CertificateAuthoritiesTypeEnum.PKCS12.getType());
        trustStore.load(null, null);
        trustStore.setCertificateEntry("ca", trustedCa);
        sslBuilder = SSLContexts.custom().loadTrustMaterial(trustStore, null);
      } else {
        throw new UnsupportedOperationException("Aucune configuration SSL valide n'a été renseignée");
      }

      return sslBuilder.build();
    } catch (Exception e) {
      throw new UnhandledEsException("Impossible d'initialiser le contexte SSL pour se connecter à ES", e);
    }
  }


}
