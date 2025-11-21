package fr.gouv.lf.engine.factory;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.json.JsonpUtils;
import fr.gouv.lf.commons.core.enums.DepartmentBocc;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccListRequest;
import fr.gouv.lf.engine.factory.list.bocc.ListBoccTextsFactory;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.search.util.ProcessingConfiguration;
import org.apache.commons.collections.CollectionUtils;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static co.elastic.clients.json.SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS;
import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link ListBoccTextsFactory}.
 *
 * @author Sopra-Steria.
 */
public class ListBoccTextsFactoryTest {

  private static final String ES_FIELD_DATE_PARUTION = "dateParution";
  private static final String ES_FIELD_NUM_PARUTION = "numParution";
  private static final String ES_FIELD_ID = "id";
  private static final String ES_FIELD_MAIN_PDF_NAME = "mainPdfName";
  private static final String ES_FIELD_ID_TECH_INJ = "idTechInjection";
  private static final String ES_FIELD_TEXTS = "texts";
  private static final String ES_FIELD_TEXTS_DEP = "texts.department";
  private static final String ES_FIELD_TEXTS_IDCC = "texts.idccs";
  private static final String ES_FIELD_AGG_COUNT_DEP = "count_department";
  private static final String ES_FIELD_AGG_COUNT_IDCC = "count_idccs";

  private ListBoccTextsFactory factory;

  @Before
  public void setUp() {
    this.factory = new ListBoccTextsFactory();
    ReflectionTestUtils.setField(factory, "objectMapper", (new ProcessingConfiguration()).objectMapper());
  }

  //@Test
  public void testBuild() {
    SearchRequest sr = factory.build(buildTextsBoccListRequest(), true);
    assertNotNull("La requete ElasticSearch générée est nulle.", sr);
    assertNotNull(sr.source());
    Query ssb = sr.query();
    assertNotNull(ssb);
    JSONObject obj = new JSONObject(JsonpUtils.toJsonString(sr, INSTANCE_REJECT_UNKNOWN_FIELDS));
    assertEquals(0, obj.get("size"));

    // Examen de la query.
    JSONObject queryBlock = obj.getJSONObject("query");
    assertNotNull("Le bloc query est nul.", queryBlock);
    JSONObject idTechInjectionBlock = queryBlock.getJSONObject("match").getJSONObject("idTechInjection");
    assertNotNull("Le bloc idTechInjection est nul.", idTechInjectionBlock);
    assertEquals("CCO20170028", idTechInjectionBlock.get("query"));
    assertEquals("NONE", idTechInjectionBlock.get("zero_terms_query"));
    assertTrue("Le paramètre fuzzy_transpositions doit valoir true.",
      Boolean.parseBoolean(idTechInjectionBlock.get("fuzzy_transpositions").toString()));
    assertFalse("Le paramètre lenient doit valoir false.",
      Boolean.parseBoolean(idTechInjectionBlock.get("lenient").toString()));
    assertEquals(1.0, idTechInjectionBlock.get("boost"));

    // Examen des aggregations.
    JSONObject aggsBlock = obj.getJSONObject("aggregations");
    assertNotNull("Le bloc des aggregations est nul.", aggsBlock);
    JSONObject nestedAggs = aggsBlock.getJSONObject("nested_doc").getJSONObject("aggregations");
    assertNotNull("Le bloc des aggregations nested est nul.", nestedAggs);
    JSONObject countDepartmentAgg = nestedAggs.getJSONObject("count_department");
    assertNotNull("Le bloc de l'aggregation sur les emetteurs de BOCC est nul.", countDepartmentAgg);
    JSONObject textsAgg = nestedAggs.getJSONObject("texts");
    assertNotNull("Le bloc des aggregations sur les textes unitaires BOCC est nul.", textsAgg);
    JSONObject countIdccsAgg = nestedAggs.getJSONObject("count_idccs");
    assertNotNull("Le bloc des aggregations sur les IDCCs des BOCC est nul.", countIdccsAgg);
  }

  @Test
  public void testBuildFacetRequest() {
    SearchRequest sr = factory.buildFacetsRequests(buildTextsBoccListRequest(), Boolean.FALSE);
    assertNotNull("La requete ElasticSearch générée est nulle.", sr);
    //assertNotNull(sr.source());
    Query ssb = sr.query();
    assertNotNull(ssb);
    JSONObject obj = new JSONObject(JsonpUtils.toJsonString(sr, INSTANCE_REJECT_UNKNOWN_FIELDS));
    System.out.println("obj:"+obj);
  }

  /**
   *
   * @param request
   * @return
   */
  private SearchRequest build (BoccListRequest request) {
    EsIndexEnum[] INDEX_BOCC = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_BOCC };
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_BOCC);
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    BoolQuery.Builder boolQueryIntoNested = new BoolQuery.Builder();
    addShouldToBoolQuery(request.getDepartments(), boolQueryIntoNested, "texts.department");
    addShouldToBoolQuery(request.getIdccs(), boolQueryIntoNested, "texts.idccs");
    boolQuery.must(QueryBuilders.match(builder -> builder
          .field("idTechInjection")
          .query(q -> q.stringValue( request.getIdMainBocc()))
        )
      )
      .should(QueryBuilders.nested(builder -> builder
          .path("texts")
          .query(boolQueryIntoNested.build()._toQuery())
          .scoreMode(ChildScoreMode.None)
          .innerHits(b -> b
            .name("spansInnerHit")
            .size(100)
            .docvalueFields(FieldAndFormat.of(q -> q.field("spans.duration")))
          )
        )
      );

    searchRequest.query(boolQuery.build()._toQuery());

    return searchRequest.build();
  }

  /**
   *
   * @param selectedItems
   * @param boolQueryIntoNested
   * @param field
   */
  private void addShouldToBoolQuery(List<String> selectedItems, BoolQuery.Builder boolQueryIntoNested, String field) {
    if (CollectionUtils.isNotEmpty(selectedItems)) {
      selectedItems.forEach(value -> boolQueryIntoNested
        .should(List.of(QueryBuilders.term().field(field).value(value).build()._toQuery()))
      );
    }
  }


  private BoccListRequest buildTextsBoccListRequest() {
    BoccListRequest request = new BoccListRequest();
    request.setIdMainBocc("CCO20170028");
    request.setDepartments(Arrays.asList(DepartmentBocc.AGR.getLabel(), DepartmentBocc.TRA.getLabel()));
    request.setIdccs(Arrays.asList("16", "8211"));
    return request;
  }
}
