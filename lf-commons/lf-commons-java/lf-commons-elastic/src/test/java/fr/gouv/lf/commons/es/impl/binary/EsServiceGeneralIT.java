package fr.gouv.lf.commons.es.impl.binary;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Properties;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.CommonsTestsUtil;
import fr.gouv.lf.commons.es.context.DefaultEsContext;
import fr.gouv.lf.commons.impl.enums.EsClusterEnum;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;

import static org.junit.Assert.*;

public class EsServiceGeneralIT {

  private static final Logger logger = LoggerFactory.getLogger(EsServiceGeneralIT.class);

  private String host;
  private Integer port;
  private String fakeHost;
  private Integer fakePort;

  @Before
  public void setUp() throws IOException {
    Properties properties = CommonsTestsUtil.getProperties("elastic.properties", EsServiceGeneralIT.class);
    assertNotNull("L'objet properties généré est nul.", properties);
    assertFalse("L'objet properties généré est vide.", properties.isEmpty());
    this.host = properties.getProperty("elastic.host");
    assertNotNull("L'host récupéré est nul.", this.host);
    this.port = Integer.parseInt(properties.getProperty("elastic.port"));
    assertNotNull("Le port récupéré est nul.", this.port);
    this.fakeHost = properties.getProperty("elastic.fake.host");
    assertNotNull("Le fakeHost récupéré est nul.", this.fakeHost);
    this.fakePort = Integer.parseInt(properties.getProperty("elastic.fake.port"));
    assertNotNull("Le fakePort récupéré est nul.", this.fakePort);
  }

  @Test
  public void checkConnectionSuccess() {
    doCount(this.port, this.host);
    // Pas d'assertion : le test sert à vérifier la connexion avec ElasticSearch.
    // Le test déclenche une exception dans le cas où la connexion ne peut être
    // établie.
  }

  @Test(expected = TechnicalException.class)
  public void checkConnectionFailPort() {
    doCount(this.fakePort, this.host);
  }

  @Test(expected = TechnicalException.class)
  public void checkConnectionFailHost() {
    doCount(this.port, this.fakeHost);
  }

  private void doCount(int port, String host) {
    // Configuration du contexte par défaut.
    DefaultEsContext.instance().createReadCluster(EsClusterEnum.LEGIFRANCE, "http", port, host);
    DefaultEsContext.instance().setDefaultCluster(EsClusterEnum.LEGIFRANCE);

    EsServiceGeneral serviceGeneral = new EsServiceGeneral();
    serviceGeneral.count(EsIndexEnum.DATA_NEXT_LEGI, MatchAllQuery.of(q -> q)._toQuery());
    serviceGeneral.count(EsIndexEnum.DATA_NEXT_LEGI, MatchAllQuery.of(q -> q)._toQuery());
  }

  @Test
  public void checkCountGreaterThan() {
    // Configuration du contexte par défaut.
    DefaultEsContext.instance().createReadCluster(EsClusterEnum.LEGIFRANCE, "http", port, host);
    DefaultEsContext.instance().setDefaultCluster(EsClusterEnum.LEGIFRANCE);

    EsServiceGeneral serviceGeneral = new EsServiceGeneral();
    long nbDocs = serviceGeneral.count(EsIndexEnum.DATA_NEXT_ARTICLE, MatchAllQuery.of(q -> q)._toQuery());
    nbDocs = serviceGeneral.count(EsIndexEnum.DATA_NEXT_ARTICLE, MatchAllQuery.of(q -> q)._toQuery());

    assertTrue(nbDocs > 10000);
  }

  @After
  public void resetSingleton() {

    try {
      Field singleton = DefaultEsContext.class.getDeclaredField("singleton");
      Field initialized = DefaultEsContext.class.getDeclaredField("initialized");

      singleton.setAccessible(true);
      initialized.setAccessible(true);
      initialized.set(DefaultEsContext.instance(), false);
      singleton.set(DefaultEsContext.class, new DefaultEsContext());

    } catch (Exception e) {
      logger.error("Impossible de réinitialiser le singleton DefaultEsContext", e);
    }
  }
}
