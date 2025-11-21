package fr.gouv.lf.engine.factory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.json.JsonpUtils;
import co.elastic.clients.json.SimpleJsonpMapper;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import fr.gouv.lf.commons.core.enums.facet.ListQuestionEcriteParlementaireFacet;
import fr.gouv.lf.commons.impl.enums.sort.QuestionParlementaireSort;
import fr.gouv.lf.engine.api.model.request.list.QuestionsEcritesParlementairesListRequest;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.engine.factory.list.ListQuestionsEcritesParlementairesFactory;
import fr.gouv.lf.search.util.ProcessingConfiguration;

import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link ListQuestionsEcritesParlementairesFactory}.
 *
 * @author Sopra-Steria.
 *
 */
public class ListQuestionsEcritesParlementairesFactoryTest extends AbstractFactoryTest<EsQuestionsEcritesParlementaires> {

  private ListQuestionsEcritesParlementairesFactory factory;

  @Before
  public void setUp() {
    this.factory = new ListQuestionsEcritesParlementairesFactory();
    ReflectionTestUtils.setField(factory, "objectMapper", (new ProcessingConfiguration()).objectMapper());
  }

  @Test
  public void testBuild_WithPeriodePublication() {
    boolean withParlements = Boolean.FALSE;
    SearchRequest sr = this.factory.build(buildRequest(withParlements));
    checksOnMainQuery(sr, withParlements);
  }

  @Test
  public void testBuild_WithAllCriterias() {
    boolean withParlements = Boolean.TRUE;
    SearchRequest sr = this.factory.build(buildRequest(withParlements));
    checksOnMainQuery(sr, withParlements);
  }

  @Test
  public void testBuildForPdfAttachment() {
    String fileName = "anq_20180025_0001_p000.pdf";
    SearchRequest sr = this.factory.buildForPdfAttachment(fileName);
    assertNotNull("La requête générée est nulle.", sr);
    assertNotNull(sr);
    assertNotNull(sr.query());
    JSONObject obj = convertToJson(sr.query());
    assertNotNull(obj);
    assertNotNull(obj.get("match_phrase"));
    JSONObject fileNameBlock = obj.getJSONObject("match_phrase").getJSONObject("fileName");
    assertNotNull(fileNameBlock);
    assertEquals(fileName, fileNameBlock.get("query"));
    assertEquals("none", fileNameBlock.get("zero_terms_query"));
    assertEquals(1.0, fileNameBlock.getFloat("boost"), 0);
  }

  @Test
  public void testTransform() {
    List<String> pdfFileNames = new ArrayList<>();
    pdfFileNames.add("REDIF_SEQ20180028.pdf");
    QuestionsEcritesParlementairesListResponse qep = this.factory.transform(buildSearchResponse(), pdfFileNames);
    assertNotNull("La question écrite parlementaire transformée est nulle.", qep);
  }

  @Test
  public void testBuildForLoadFacet() {
    QuestionsEcritesParlementairesListRequest request = new QuestionsEcritesParlementairesListRequest();
    request.setPeriodePublication("01/07/2020 > 10/07/2020");
    SearchRequest sr = this.factory.buildForLoadFacet(request);
    JSONObject obj = new JSONObject(JsonpUtils.toJsonString(sr, SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS));
    assertNotNull(obj);
    assertEquals(0, obj.get("size"));
    JSONObject aggBlock = obj.getJSONObject("aggregations");
    assertNotNull(aggBlock);
    JSONObject termsBlock = aggBlock.getJSONObject(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName())
        .getJSONObject("terms");
    assertNotNull(termsBlock);
    assertEquals(0, termsBlock.get("shard_min_doc_count"));
    assertEquals("emetteur", termsBlock.get("field"));
    assertEquals(10, termsBlock.get("size"));
    assertFalse((boolean) termsBlock.get("show_term_doc_count_error"));
    assertEquals(1, termsBlock.get("min_doc_count"));
  }

  /**
   * Methode permettant d'effectuer une verification complete de la structure de
   * la requete dans l'index {@code data_questions_ecrites}.
   *
   * @param sr  SearchRequest vers l'index {@code data_questions_ecrites}.
   * @param withParlements {@code true} si des types de parlements sont fournis,
   * {@code false} sinon.
   */
  private void checksOnMainQuery(SearchRequest sr, boolean withParlements) {
    assertNotNull("La requete ElasticSearch générée est nulle.", sr);
    assertNotNull(sr.source());
    assertNotNull(sr.query());
    JSONObject obj = convertToJson(sr.query());
    assertNotNull(obj);
    JSONObject mainBoolBlock = obj.getJSONObject("bool");
    assertNotNull("Le bloc root bool est nul.", mainBoolBlock);
    JSONArray mustArray = mainBoolBlock.getJSONArray("must");
    assertNotNull("Le tableau de must est vide.", mustArray);
    assertEquals(withParlements ? 2 : 1, mustArray.length());
    JSONObject subBoolBlock = (JSONObject) mustArray.get(0);
    assertNotNull("Le bloc secondaire bool est nul.", subBoolBlock);
    JSONArray shouldArray = subBoolBlock.getJSONObject("bool").getJSONArray("should");
    assertNotNull("Le tableau de should est vide.", shouldArray);
    assertEquals(1, shouldArray.length());
    JSONObject rangeBlock = (JSONObject) shouldArray.get(0);
    assertNotNull("Le bloc range est nul.", rangeBlock);
    JSONObject dateJOBlock = rangeBlock.getJSONObject("range").getJSONObject("dateParution");
    assertNotNull("Le bloc dateParution est nul.", dateJOBlock);
    assertEquals("2018-01-20T00:00:00.000+0000", dateJOBlock.get("gte"));
    assertEquals(1.0, dateJOBlock.getFloat("boost"), 0);
    assertEquals("2020-08-10T00:00:00.000+0000", dateJOBlock.get("lte"));
    if (withParlements) {
      JSONObject secondMustBlock = (JSONObject) mustArray.get(1);
      assertNotNull("Le second bloc must est nul.", secondMustBlock);
      JSONArray subShouldArray = secondMustBlock.getJSONObject("bool").getJSONArray("should");
      assertNotNull("Le tableau de should est vide.", subShouldArray);
      assertEquals(2, subShouldArray.length());
      for (int i = 0; i < subShouldArray.length(); i++) {
        JSONObject partOfShouldArray = (JSONObject) subShouldArray.get(i);
        JSONObject termBlock = partOfShouldArray.getJSONObject("term");
        assertNotNull("Le bloc term est nul.", termBlock);
        assertEquals(1.0, termBlock.getJSONObject("emetteur").getFloat("boost"), 0);
        assertNotNull("Aucun type de parlement n'est renseigné.",
            termBlock.getJSONObject("emetteur").get("value"));
      }
    }
  }

  /**
   * Methode permettant de creer une requete de recherche des questions ecrites parlementaires.
   *
   * @param withParlements {@code true} si des types de parlements sont fournis, {@code false} sinon.
   * @return Une requete de recherche des questions ecrites parlementaires.
   */
  private QuestionsEcritesParlementairesListRequest buildRequest(boolean withParlements) {
    QuestionsEcritesParlementairesListRequest request = new QuestionsEcritesParlementairesListRequest();
    request.setPeriodePublication("20/01/2018 -> 10/08/2020");
    request.setPageNumber(1);
    request.setPageSize(10);
    request.setSortValue(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_ASC.name());
    request.setParlementTypes(withParlements ? Arrays.asList("AN", "SENAT") : new ArrayList<>());
    return request;
  }

}
