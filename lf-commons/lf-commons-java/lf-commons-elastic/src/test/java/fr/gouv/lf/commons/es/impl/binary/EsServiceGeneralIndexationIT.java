package fr.gouv.lf.commons.es.impl.binary;

import co.elastic.clients.elasticsearch._types.Result;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import fr.gouv.lf.commons.core.util.CommonsTestsUtil;
import fr.gouv.lf.commons.es.context.DefaultEsContext;
import fr.gouv.lf.commons.es.impl.enums.EsIndexTestEnum;
import fr.gouv.lf.commons.es.impl.model.Data;
import fr.gouv.lf.commons.impl.enums.EsClusterEnum;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;
import java.util.Properties;

import static org.junit.Assert.*;

public class EsServiceGeneralIndexationIT {

  private static String scheme;
  private static String host;
  private static int port;

  private static EsServiceAdmin serviceAdmin;
  private static EsServiceGeneral serviceGeneral;

  @BeforeClass
  public static void setUp() throws IOException {
    Properties properties = CommonsTestsUtil.getProperties("elastic.properties", EsServiceGeneralIT.class);
    assertNotNull("L'objet properties généré est nul.", properties);
    assertFalse("L'objet properties généré est vide.", properties.isEmpty());
    host = properties.getProperty("elastic.host");
    assertNotNull("L'host récupéré est nul.", host);
    port = Integer.parseInt(properties.getProperty("elastic.port"));
    assertNotNull("Le port récupéré est nul.", port);
    scheme = properties.getProperty("elastic.scheme");
    assertNotNull("Le protocole récupéré est nul.", scheme);

    DefaultEsContext.instance().createReadCluster(EsClusterEnum.LEGIFRANCE, scheme, port, host);
    DefaultEsContext.instance().createWriteCluster(EsClusterEnum.LEGIFRANCE, scheme, port, host);
    DefaultEsContext.instance().setDefaultCluster(EsClusterEnum.LEGIFRANCE);

    serviceAdmin = new EsServiceAdmin();
    serviceGeneral = new EsServiceGeneral();

    // Création de l'index de test
    serviceAdmin.createIndex(EsIndexTestEnum.TEST);
    assertTrue(serviceAdmin.indexExists(EsIndexTestEnum.TEST));
  }

  @AfterClass
  public static void tearDown() {
    // Suppression de l'index de test
    serviceAdmin.deleteIndex(EsIndexTestEnum.TEST);
    assertFalse(serviceAdmin.indexExists(EsIndexTestEnum.TEST));
  }

  @Test
  public void checkIndexDataWithId() {
    IndexResponse response = serviceGeneral.index(EsIndexTestEnum.TEST, new Data("this is a test"), "ID_1");
    assertNotNull("La réponse de l'indexation est nulle.", response);
    assertEquals("La réponse de l'indexation doit être Created", Result.Created, response.result());
    assertEquals("L'identifiant technique de la données créée n'est pas correct", "ID_1", response.id());
  }

  @Test
  public void checkIndexDataWithoutId() {
    IndexResponse response = serviceGeneral.index(EsIndexTestEnum.TEST, new Data("this is a test"));
    assertNotNull("La réponse de l'indexation est nulle.", response);
    assertEquals("La réponse de l'indexation doit être Created", Result.Created, response.result());
    assertNotNull("L'identifiant technique de la données créée n'est pas correct", response.id());
  }

  @Test
  public void checkExecuteGet() {
    serviceGeneral.index(EsIndexTestEnum.TEST, new Data("check execute get"), "ID_EXECUTE_GET");
    GetResponse<Data> executeGet = serviceGeneral.executeGet(GetRequest.of(gr -> gr
      .index(EsIndexTestEnum.TEST.getName())
      .id("ID_EXECUTE_GET")
    ), Data.class);
    assertNotNull("La réponse de la recherche est nulle.", executeGet);
    assertTrue("La réponse de la recherche ne contient pas de hits.", executeGet.found());
    assertEquals("Le contenu de l'enregistrement ne correspond pas.", "check execute get", executeGet.source().getMessage());
  }

  @Test
  public void checkExecuteSearch() {
    serviceGeneral.index(EsIndexTestEnum.TEST, new Data("check execute search"));
    SearchResponse<Data> executeSearch = serviceGeneral.executeSearch(SearchRequest.of(sr -> sr
      .index(EsIndexTestEnum.TEST.getName())
      .query(q -> q
        .matchAll(ma -> ma))
    ), Data.class);
    assertNotNull("La réponse de la recherche est nulle.", executeSearch);
    assertNotNull("La réponse de la recherche ne contient pas de hits.", executeSearch.hits());
    assertFalse("La réponse de la recherche ne contient pas de hits.", executeSearch.hits().hits().isEmpty());
    assertNotNull("La réponse de la recherche ne contient pas de hits.", executeSearch.hits().hits().getFirst().source());
    assertTrue("La réponse de la recherche ne contient pas de hits.", executeSearch.hits().hits().stream().allMatch(hit -> hit.source() instanceof Data));
  }

  @Test
  public void checkExecuteScroll() {
    for (int i = 0; i < 100; i++) {
      serviceGeneral.index(EsIndexTestEnum.TEST, new Data("check execute scroll " + i), "ID_SCROLL" + i);
    }
    int count = 0;
    ResponseBody<Data> executeSearch = serviceGeneral.executeSearch(SearchRequest.of(sr -> sr
      .index(EsIndexTestEnum.TEST.getName())
      .query(q -> q.matchAll(ma -> ma))
      .scroll(t -> t.time("60s"))
    ), Data.class);
    count += executeSearch.hits().hits().size();
    do {
      executeSearch = serviceGeneral.executeScroll(executeSearch, Data.class);
      count += executeSearch.hits().hits().size();
    } while(!executeSearch.hits().hits().isEmpty());
    assertTrue("Le scroll n'a pas parcouru tous les éléments de l'index. [expected]: 100 - [count]:" + count, count >= 100);
  }

  @Test
  public void checkSegmentedSearch() {
    for (int i = 0; i < 10; i++) {
      serviceGeneral.index(EsIndexTestEnum.TEST, new Data("check execute segmented search " + i),
        "ID_SEGMENTED_SEARCH_" + i);
    }

    SearchRequest searchRequest = SearchRequest.of(sr -> sr
      .index(EsIndexTestEnum.TEST.getName())
      .searchType(co.elastic.clients.elasticsearch._types.SearchType.DfsQueryThenFetch)
    );
    MatchAllQuery matchAllQuery = MatchAllQuery.of(ma -> ma);

    SearchRequest segmentedSearchRequest = SearchRequest.of(fn -> fn
      .index(searchRequest.index())
      .searchType(searchRequest.searchType())
      .query(matchAllQuery)
      .size(5)
    );

    SearchResponse<Data> executeSearch = serviceGeneral.executeSearch(segmentedSearchRequest, Data.class);

    assertNotNull("La réponse de la recherche est nulle.", executeSearch);
    assertNotNull("La réponse de la recherche ne contient pas de hits.", executeSearch.hits());
    assertFalse("La réponse de la recherche ne contient pas de hits.", executeSearch.hits().hits().isEmpty());
    assertNotNull("La réponse de la recherche ne contient pas de hits.",
      executeSearch.hits().hits().getFirst().source());
    assertTrue("La réponse de la recherche ne contient pas de hits.",
      executeSearch.hits().hits().stream().allMatch(hit -> hit.source() instanceof Data));
    assertEquals("La réponse n'est pas limitée à 5 résultats.", 5, executeSearch.hits().hits().size());
  }

}
