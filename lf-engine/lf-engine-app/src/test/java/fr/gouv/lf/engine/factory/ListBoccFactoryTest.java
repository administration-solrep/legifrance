package fr.gouv.lf.engine.factory;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.json.JsonpUtils;
import fr.gouv.lf.engine.api.model.request.list.bocc.GlobalBoccListRequest;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.factory.list.bocc.ListBoccFactory;
import fr.gouv.lf.search.util.ProcessingConfiguration;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;

import static co.elastic.clients.json.SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS;
import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link ListBoccFactory}.
 *
 * @author Sopra-Steria.
 *
 */
public class ListBoccFactoryTest extends AbstractFactoryTest {

  private ListBoccFactory factory;

  @Before
  public void setUp() {
    this.factory = new ListBoccFactory();
    ReflectionTestUtils.setField(factory, "objectMapper", (new ProcessingConfiguration()).objectMapper());
  }

  @Test
  public void testBuild() {
    SearchRequest sr = this.factory.build(buildGlobalBoccListRequest());
    assertNotNull("La requete ElasticSearch générée est nulle.", sr);
    assertNotNull(sr.source());
    Query ssb = sr.query();
    assertNotNull(ssb);
    JSONObject obj = new JSONObject(JsonpUtils.toJsonString(sr, INSTANCE_REJECT_UNKNOWN_FIELDS));

    // Examen de la query.
    assertNotNull(ssb);
    JSONObject objQuery = convertToJson(ssb);
    assertNotNull(objQuery);
    JSONArray mustArray = objQuery.getJSONObject("bool").getJSONArray("must");
    assertNotNull("Le tableau des must est vide ou nul.", mustArray);
    JSONObject boolBlock = (JSONObject) mustArray.get(0);
    JSONArray shouldArray = boolBlock.getJSONObject("bool").getJSONArray("should");
    assertNotNull("Le tableau des should est vide ou nul.", shouldArray);
    JSONObject rangeBlock = (JSONObject) shouldArray.get(0);
    assertNotNull("Le bloc range est vide ou nul.", rangeBlock);
    JSONObject dateParutionBlock = rangeBlock.getJSONObject("range").getJSONObject("globalBocc.dateParution");
    assertNotNull("Le bloc dateParution est vide ou nul.", dateParutionBlock);
    String fromField = dateParutionBlock.getString("gte");
    assertTrue("Le champs from pour la dateParution est vide ou nul.", StringUtils.isNotEmpty(fromField));

    // Examen du tri par date.
    JSONArray sortBlock = obj.getJSONArray("sort");
    assertNotNull("Le bloc sort est nul.", sortBlock);
    JSONObject dateParutionBlockSort = (JSONObject) sortBlock.get(0);
    JSONObject globalBoccDateParution = dateParutionBlockSort.getJSONObject("globalBocc.dateParution");
    assertNotNull("Le bloc globalBoccDateParution est nul.", globalBoccDateParution);
    assertEquals("_last", globalBoccDateParution.get("missing"));
    assertEquals("desc", globalBoccDateParution.get("order"));

    // Examen des parametres de pagination.
    assertEquals(0, obj.get("from"));
    assertEquals(10, obj.get("size"));

    // Examen des champs a retourner.
    JSONObject sourceBlock = obj.getJSONObject("_source");
    assertNotNull("Le bloc _source est nul.", sourceBlock);
    assertTrue("Le tableau des champs exclus est vide.", sourceBlock.getJSONArray("excludes").isNull(0));
    assertFalse("Le tableau des champs inclus est vide.", sourceBlock.getJSONArray("includes").isNull(0));
    assertFalse("Le tableau des champs inclus est vide.", sourceBlock.getJSONArray("includes").isNull(1));
  }

  @Test
  public void testTransform() {
    BoccGlobalListResponse transformedResponse = this.factory.transform(
      super.buildSearchResponse(),
      Arrays.asList("boc_20160048_0000_0001.pdf","boc_20160048_0000_0002.pdf")
    );
    assertNotNull("La réponse transformée est non nulle.", transformedResponse);
  }

  private GlobalBoccListRequest buildGlobalBoccListRequest() {
    GlobalBoccListRequest request = new GlobalBoccListRequest();
    request.setPageNumber(1);
    request.setIntervalPublication("01/01/2020 -> 03/03/2020");
    request.setPageSize(10);
    return request;
  }

}
