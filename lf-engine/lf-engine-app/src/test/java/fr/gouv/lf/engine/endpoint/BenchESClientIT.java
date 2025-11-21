package fr.gouv.lf.engine.endpoint;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.es.context.DefaultEsContext;
import fr.gouv.lf.commons.es.impl.binary.EsServiceGeneral;
import fr.gouv.lf.commons.impl.enums.EsClusterEnum;
import fr.gouv.lf.engine.factory.get.GetLegiFullTextFactory;
import fr.gouv.lf.engine.util.LegiSourceIncludeOption;
import org.junit.*;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = BenchEsApplication.class)
@TestPropertySource(
  locations = "classpath:application-it.properties")
public class BenchESClientIT {

  @Value("${elasticsearch.scheme}")
  protected String scheme;

  @Value("${elasticsearch.hosts}")
  protected String[] hosts;

  @Value("${elasticsearch.http.port}")
  private int httpPort;

  @Value("${bench.id}")
  private String jorfText;

  private static final Logger logger = LoggerFactory.getLogger(BenchESClientIT.class);

  private static int TIR = 10;

  private SearchRequest request;
  private EsServiceGeneral instantiateESGeneral;
  private final List<Long> results = new ArrayList<>();
  private GetLegiFullTextFactory getLegiFullTextFactory;

  @Before
  public void init() throws InterruptedException{
    getLegiFullTextFactory = new GetLegiFullTextFactory();
    request = getRequest();
    instantiateESGeneral = instantiateESGeneral();
    test(false,0);
  }

  @Test
  @Ignore
  public void testConsultLoda() {

    for (int i = 1; i <= TIR; i++) {
      test(i);
    }

  }

  @After
  public void report(){
    logger.info("====================================================================================> Voir le rapport de résultat");
    System.out.println ("Roundtrip de chaque requête du High-Level Rest Client, en ms");
    for (long l:results){
      System.out.println (l + " ms");
    }
    System.out.println ("Temps moyen: " + Math.round(results.stream().mapToDouble(d -> d)
      .average()
      .orElse(0.0)) + " ms");
    logger.info("Fin de rapport de résultat <=====================================================================================");
  }

  private void test(int rowTestNumber) {
    test(true, rowTestNumber);
  }

  private void test(boolean log, int rowTestNumber) {

    if (log) logger.info("Execute request");
    long currentTimeMillis = System.currentTimeMillis();
    SearchResponse<Object> executeSearch = instantiateESGeneral.executeSearch(request, Object.class);
    long timeSpent = System.currentTimeMillis() - currentTimeMillis;
    Assert.assertNotNull(executeSearch);
    if (log){
      logger.info("fin de requête : {} ", timeSpent);
      results.add(timeSpent);
      logger.info("response : {} ...", executeSearch.toString().substring(0, 1024));
    }
  }

  private EsServiceGeneral instantiateESGeneral() {
    logger.info("Init elasticservice");
    DefaultEsContext.instance().createReadCluster(EsClusterEnum.LEGIFRANCE, scheme, httpPort, hosts);
    return new EsServiceGeneral(DefaultEsContext.instance(), EsClusterEnum.LEGIFRANCE);
  }

  private SearchRequest getRequest() {
    return getLegiFullTextFactory.build(
        LegiSourceIncludeOption.ALL,
        jorfText,
        new Date(2021 - 1900, Calendar.JANUARY, 22),
        null,
        null,
        false)
      .build();
  }

}
