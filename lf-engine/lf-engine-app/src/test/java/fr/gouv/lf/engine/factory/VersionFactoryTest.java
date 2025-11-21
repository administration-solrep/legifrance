package fr.gouv.lf.engine.factory;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import fr.gouv.lf.engine.factory.version.VersionFactory;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;


/**
 * Classe abstraite regroupant le code commun utilise pour les classes de tests des versions factories.
 *
 * @author Sopra-Steria.
 *
 */
public class VersionFactoryTest {
  private SearchRequest searchRequestForYear;
  private VersionFactory versionFactory;

  @Before
  public void init() {
    versionFactory = new VersionFactory();
  }

  @Test
  public void buildQueryForYearsTEST_1() {
    searchRequestForYear = versionFactory.buildForYears("LEGITEXT0000", 2020, 2999).build();

    Query qb = searchRequestForYear.query();

    assertNotNull(qb);

    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    JSONObject queryStringBlock = obj.getJSONObject("bool");
    JSONArray shouldArray = queryStringBlock.getJSONArray("must");
    JSONObject boolBlock = (JSONObject) shouldArray.get(1);
    JSONObject title = boolBlock.getJSONObject("nested").getJSONObject("query").getJSONObject("range").getJSONObject("chronoLEGI.title");
    JSONObject inner_hits = boolBlock.getJSONObject("nested").getJSONObject("inner_hits");

    assertEquals(10, inner_hits.get("size"));
    assertEquals(2020, title.getInt("gte"));
    assertEquals(2999, title.getInt("lte"));
  }

  @Test
  public void buildQueryForYearsTEST_2() {
    searchRequestForYear = versionFactory.buildForYears("LEGITEXT0000", 2019, 2019).build();

    Query qb = searchRequestForYear.query();

    assertNotNull(qb);

    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    JSONObject queryStringBlock = obj.getJSONObject("bool");
    JSONArray shouldArray = queryStringBlock.getJSONArray("must");
    JSONObject boolBlock = (JSONObject) shouldArray.get(1);
    JSONObject title = boolBlock.getJSONObject("nested").getJSONObject("query").getJSONObject("range").getJSONObject("chronoLEGI.title");
    JSONObject inner_hits = boolBlock.getJSONObject("nested").getJSONObject("inner_hits");

    assertEquals(10, inner_hits.get("size"));
    assertEquals(2019, title.getInt("gte"));
    assertEquals(2019, title.getInt("lte"));
  }
}
