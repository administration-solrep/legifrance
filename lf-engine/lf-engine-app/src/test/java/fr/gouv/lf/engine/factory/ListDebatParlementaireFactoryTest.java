package fr.gouv.lf.engine.factory;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.json.JsonpUtils;
import fr.gouv.lf.commons.core.enums.facet.ListDebatsParlementairesFacet;
import fr.gouv.lf.commons.impl.enums.sort.DebatParlementaireSort;
import fr.gouv.lf.engine.api.model.request.list.DebatsParlementairesListRequest;
import fr.gouv.lf.engine.factory.list.ListDebatParlementaireFactory;
import fr.gouv.lf.search.util.ProcessingConfiguration;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;

import static co.elastic.clients.json.SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS;
import static org.junit.Assert.*;

/**
 * Classe de tests utilisee pour {@link ListDebatParlementaireFactory}.
 *
 * @author Sopra-Steria.
 */
public class ListDebatParlementaireFactoryTest extends AbstractFactoryTest {

  private ListDebatParlementaireFactory factory;

  @Before
  public void setUp() {
    this.factory = new ListDebatParlementaireFactory();
    ReflectionTestUtils.setField(factory, "objectMapper", (new ProcessingConfiguration()).objectMapper());
  }

  @Test
  public void testBuildForDebatMetadata() {
    SearchRequest sr = this.factory.buildForDebatMetadata("SENAT_03122019.pdf");
    assertNotNull("La requete ElasticSearch générée est nulle.", sr);
    //assertNotNull(sr.source());
    Query ssb = sr.query();
    assertNotNull(ssb);
    JSONObject obj = convertToJson(ssb);
    assertNotNull(obj);
    assertNotNull(obj.get("match_phrase"));
    JSONObject fileNameBlock = obj.getJSONObject("match_phrase").getJSONObject("fileName");
    assertNotNull(fileNameBlock);
    assertEquals("SENAT_03122019.pdf", fileNameBlock.get("query"));
    assertEquals("none", fileNameBlock.get("zero_terms_query"));
    assertEquals(1.0, fileNameBlock.getFloat("boost"), 0);
  }

  @Test
  public void testBuild() {
    SearchRequest sr = this.factory.build(buildRequest()).build();
    assertNotNull("La requete ElasticSearch générée est nulle.", sr);
    assertNotNull(sr.source());
    Query ssb = sr.query();
    assertNotNull(ssb);
    JSONObject obj = convertToJson(ssb);
    assertNotNull(obj);
    JSONArray mustArray = obj.getJSONObject("bool").getJSONArray("must");
    assertNotNull(mustArray);
    JSONObject boolBlock = (JSONObject) mustArray.get(0);
    assertNotNull(boolBlock);
    JSONArray shouldArray = boolBlock.getJSONObject("bool").getJSONArray("should");
    assertNotNull(shouldArray);
    JSONObject elementOfShouldBlock = (JSONObject) shouldArray.get(0);
    assertNotNull(elementOfShouldBlock);
    assertEquals("2019-12-11T00:00:00.000+0000", elementOfShouldBlock.getJSONObject("term").getJSONObject("dateSeance").get("value"));
  }

  @Test
  public void testBuildForLoadFacet() {
    DebatsParlementairesListRequest request = new DebatsParlementairesListRequest();
    request.setDateParution("01/07/2020 > 10/07/2020");
    SearchRequest sr = this.factory.buildForLoadFacet(request).build();
    assertNotNull(sr.query());
    JSONObject obj = new JSONObject(JsonpUtils.toJsonString(sr, INSTANCE_REJECT_UNKNOWN_FIELDS));
    assertNotNull(obj);
    assertEquals(0, obj.get("size"));
    JSONObject aggBlock = obj.getJSONObject("aggregations");
    assertNotNull(aggBlock);
    JSONObject termsBlock = aggBlock.getJSONObject(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName())
        .getJSONObject("terms");
    assertNotNull(termsBlock);
    assertEquals(0, termsBlock.get("shard_min_doc_count"));
    assertEquals("typeAssemblee", termsBlock.get("field"));
    assertEquals(10, termsBlock.get("size"));
    assertFalse((boolean) termsBlock.get("show_term_doc_count_error"));
    assertEquals(1, termsBlock.get("min_doc_count"));
  }


  private DebatsParlementairesListRequest buildRequest() {
    DebatsParlementairesListRequest request = new DebatsParlementairesListRequest();
    request.setDateParution("11/12/2019");
    request.setPageNumber(2);
    request.setPageSize(25);
    request.setSortValue(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_ASC.name());
    request.setTypesPublication(new ArrayList<>());
    return request;
  }


}
