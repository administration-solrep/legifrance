package fr.gouv.lf.search.util;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Classe de tests pour l'utilitaire {@link QueryBuilderUtils}.
 *
 * @author Sopra-Steria.
 */
public class QueryBuilderUtilsTest {

  private final static String REF_MUST = "must";
  private final static String REF_MATCH = "match";
  private final static String REF_NAME = "name";
  private final static String REF_BOOL = "bool";
  private final static String REF_BOOST = "boost";
  private final static String REF_SHOULD = "should";
  private final static String REF_QUERY = "query";
  private final static String REF_MATCH_ALL = "match_all";
  private final static String REF_QUERY_STRING = "query_string";
  private final static String REF_MUST_NOT = "must_not";
  private final static String REF_MATCH_PHRASE = "match_phrase";
  private final static String REF_MINIMUM_SHOULD_MATCH = "minimum_should_match";
  private final static String REF_SYNONYMS_PHASE = "auto_generate_synonyms_phrase_query";
  private final static String REF_ZERO_TERM_QUERY = "zero_terms_query";
  private final static String REF_FUZZY_TRANSPOS = "fuzzy_transpositions";
  private final static String REF_PREFIX_LENGTH = "prefix_length";
  private final static String REF_OPERATOR = "operator";
  private final static String REF_LENIENT = "lenient";
  private final static String REF_TERMS = "terms";
  private final static String REF_SQS = "simple_query_string";
  private final static String REF_ANALYZE_WILDCARD = "analyze_wildcard";
  private final static String REF_DEFAULT_OPERATOR = "default_operator";
  private final static String REF_WILDCARD = "wildcard";
  private final static String REF_FLAGS = "flags";
  private final static String REF_MAX_EXPANSIONS = "max_expansions";

  private final static String M_GENERATED_JSON = "L'objet JSON généré est nul.";
  private final static String M_REQUEST_NULL = "La requête générée est nulle.";
  private final static String M_NULL_OU_VIDE = "L'élément généré est null ou vide.";
  private final static String M_NULL_EXTRACTED_BLOCK = "Le bloc extrait de la requête est nul ou n'existe pas.";

  @Test
  public void testBuildValueFromFields() {
    String value = "/eli/decret/2018/2/13/2018-94/jo/texte";
    List<String> fields = new ArrayList<>();
    fields.add("idEli");
    fields.add("idEliAlias");
    Query qb = QueryBuilderUtils.buildValueFromFields(fields, value);
    assertTrue(qb.isBool());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);

    assertNotNull(M_GENERATED_JSON, obj);
    JSONArray arrayOfShould = obj.getJSONObject(REF_BOOL).getJSONArray(REF_SHOULD);
    assertNotNull(arrayOfShould);
    assertEquals(2, arrayOfShould.length());
    for (int i = 0; i < arrayOfShould.length(); i++) {
      JSONObject shouldBlock = (JSONObject) arrayOfShould.get(i);
      JSONObject mp = shouldBlock.getJSONObject(REF_MATCH_PHRASE);
      assertNotNull(mp);
      assertEquals(value, mp.getJSONObject(fields.get(i)).getString(REF_QUERY));
    }
    assertEquals("1", obj.getJSONObject(REF_BOOL).getString(REF_MINIMUM_SHOULD_MATCH));
  }

  @Test
  public void testbuildNestedAndShouldQuery() {
    List<String> fields = new ArrayList<>();
    fields.add("articles.idEli");
    fields.add("articles.idEliAlias");
    String value = "/eli/loi/2018/6/25/INTX1733825L/jo/article_1";

    Query qb = QueryBuilderUtils.buildNestedAndShouldQuery(fields, 1, value);

    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
  }

  @Test
  public void testBuildValueFromFields_Withoutinputs() {
    Query qb = QueryBuilderUtils.buildValueFromFields(new ArrayList<>(), null);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
  }

  @Test
  public void testBuildShouldMatchesQuery_WithFullArray() {
    String[] values = new String[] { "/eli/decret/2018/2/13/JUSC1732516D/jo/texte",
      "/eli/decret/2018/2/13/2018-94/jo/texte" };
    Query qb = QueryBuilderUtils.buildShouldMatchesQuery(values, "idEli");
    assertTrue(qb.isBool());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONArray jsonArray = obj.getJSONObject(REF_BOOL).getJSONArray(REF_SHOULD);
    assertEquals(2, jsonArray.length());
    for (int i = 0; i < jsonArray.length(); i++) {
      JSONObject idEliBlock = jsonArray.getJSONObject(i).getJSONObject(REF_MATCH).getJSONObject("idEli");
      assertEquals(values[i], idEliBlock.getString(REF_QUERY));
      assertEquals("or", idEliBlock.getString(REF_OPERATOR));
      assertEquals(0, idEliBlock.get(REF_PREFIX_LENGTH));
      assertEquals(50, idEliBlock.get(REF_MAX_EXPANSIONS));
      assertFalse((Boolean) idEliBlock.get(REF_LENIENT));
      assertTrue((Boolean) idEliBlock.get(REF_FUZZY_TRANSPOS));
      assertTrue((Boolean) idEliBlock.get(REF_SYNONYMS_PHASE));
      assertEquals(1.0, idEliBlock.getFloat(REF_BOOST), 0);
      assertEquals("none", idEliBlock.getString(REF_ZERO_TERM_QUERY));
    }
  }

  @Test
  public void testBuildShouldMatchesQuery_WithEmptyArray() {
    String[] values = new String[] {};
    Query qb = QueryBuilderUtils.buildShouldMatchesQuery(values, REF_NAME);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
  }

  @Test
  public void testBuildWildcardCriteria_WithUniqueValue() {
    String testValue = "LEGITEXT*";
    Query qb = QueryBuilderUtils.buildWildcardCriteria(testValue, REF_NAME);
    assertTrue(qb.isWildcard());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject blocName = obj.getJSONObject(REF_WILDCARD).getJSONObject(REF_NAME);
    assertNotNull("Le bloc name extrait est nul.", blocName);
    assertEquals(testValue, blocName.get(REF_WILDCARD));
    assertEquals(1.0, blocName.getFloat(REF_BOOST), 0);
  }

  @Test
  public void testBuildWildcardCriteria_WithListOfValues() {
    List<String> values = new ArrayList<>();
    values.add("*LEGIARTI*");
    values.add("LEGITEXT*");
    Query qb = QueryBuilderUtils.buildWildcardCriteria(values, REF_NAME);
    assertTrue(qb.isBool());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONArray jsonArray = obj.getJSONObject(REF_BOOL).getJSONArray(REF_SHOULD);
    assertEquals(2, jsonArray.length());
    for (int i = 0; i < jsonArray.length(); i++) {
      JSONObject element = (JSONObject) jsonArray.get(i);
      assertNotNull(M_NULL_EXTRACTED_BLOCK, element);
      JSONObject name = element.getJSONObject(REF_WILDCARD).getJSONObject(REF_NAME);
      assertNotNull(M_NULL_EXTRACTED_BLOCK, name);
      assertEquals(values.get(i), name.getString(REF_WILDCARD));
    }
  }

  @Test
  public void testBuildWildcardCriteria_WithEmptyListOfValues() {
    List<String> values = new ArrayList<>();
    Query qb = QueryBuilderUtils.buildWildcardCriteria(values, REF_NAME);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject ma = obj.getJSONObject(REF_MATCH_ALL);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, ma);
  }

  @Test
  public void testBuildSimpleQueryStringCriteria() {
    List<String> cids = new ArrayList<>();
    cids.add("CONSTEXT000017664916");
    cids.add("CONSTEXT000017664917");
    Query qb = QueryBuilderUtils.buildSimpleQueryStringCriteria(cids, "cid", Operator.And);
    assertTrue(qb.isBool());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONArray arrayOfShould = obj.getJSONObject(REF_BOOL).getJSONArray(REF_SHOULD);
    assertEquals(2, arrayOfShould.length());
    for (int i = 0; i < arrayOfShould.length(); i++) {
      JSONObject shouldBlock = (JSONObject) arrayOfShould.get(i);
      JSONObject sqs = shouldBlock.getJSONObject(REF_SQS);
      assertNotNull(M_NULL_EXTRACTED_BLOCK, sqs);
      assertEquals(cids.get(i), sqs.get(REF_QUERY));
      assertEquals("PHRASE|WHITESPACE", sqs.get(REF_FLAGS));
      assertEquals(1.0, sqs.getFloat(REF_BOOST), 0);
      assertEquals(0, sqs.get("fuzzy_prefix_length"));
      assertEquals(50, sqs.get("fuzzy_max_expansions"));
      assertEquals("and", sqs.getString(REF_DEFAULT_OPERATOR));
      assertFalse((Boolean) sqs.get(REF_ANALYZE_WILDCARD));
      assertTrue((Boolean) sqs.get(REF_FUZZY_TRANSPOS));
      assertTrue((Boolean) sqs.get(REF_SYNONYMS_PHASE));
    }
  }

  @Test
  public void testBuildExactDateCriteria() {
    Date date = new Date();
    String fieldName = "dateParution";
    BoolQuery.Builder qb = QueryBuilderUtils.buildExactDateCriteria(date, fieldName);

    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject mustBlock = (JSONObject) obj.getJSONObject(REF_BOOL).getJSONArray(REF_MUST).get(0);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, mustBlock);
    JSONObject termBlock = mustBlock.getJSONObject("term");
    assertNotNull(M_NULL_EXTRACTED_BLOCK, termBlock);
    assertNotNull(termBlock.getJSONObject(fieldName).get("value"));
    assertEquals(1.0, termBlock.getJSONObject(fieldName).getFloat(REF_BOOST), 0);
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithNoFlag_WithMapOfValues() {
    String fieldName = "raison_sociale";
    Map<String, Float> fields = new HashMap<>();
    fields.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(), EsField.RAISON_SOCIALE_SEARCH.getWeight());
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(fields, fieldName, Operator.And);
    assertTrue(qb.isSimpleQueryString());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject sqs = obj.getJSONObject(REF_SQS);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, sqs);
    assertEquals(fieldName, sqs.get(REF_QUERY));
    assertEquals("and", sqs.get(REF_DEFAULT_OPERATOR));
    assertFalse((Boolean) sqs.get(REF_ANALYZE_WILDCARD));
    assertTrue((Boolean) sqs.get(REF_FUZZY_TRANSPOS));
    assertTrue((Boolean) sqs.get(REF_SYNONYMS_PHASE));
    assertEquals(1.0, sqs.getFloat(REF_BOOST), 0);
    assertEquals(0, sqs.get("fuzzy_prefix_length"));
    assertEquals(50, sqs.get("fuzzy_max_expansions"));
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithNoFlag_WithNullValue() {
    String fieldName = "";
    Map<String, Float> fields = new HashMap<>();
    fields.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(), EsField.RAISON_SOCIALE_SEARCH.getWeight());
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(fields, fieldName, Operator.And);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithNoFlag_WithListOfValues() {
    String fieldName = "institution";
    List<String> values = new ArrayList<>();
    values.add("TRIBUNAL_ADMINISTATIF");
    values.add("COURS_APPEL");
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(fieldName, values, Operator.Or);
    assertTrue(qb.isBool());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONArray arrayOfShould = obj.getJSONObject(REF_BOOL).getJSONArray(REF_SHOULD);
    assertEquals(2, arrayOfShould.length());
    for (int i = 0; i < arrayOfShould.length(); i++) {
      JSONObject shouldBlock = (JSONObject) arrayOfShould.get(i);
      JSONObject sqs = shouldBlock.getJSONObject(REF_SQS);
      assertNotNull(M_NULL_EXTRACTED_BLOCK, sqs);
      assertEquals("or", sqs.getString(REF_DEFAULT_OPERATOR));
      assertEquals(values.get(i), sqs.get(REF_QUERY));
      assertEquals("NONE", sqs.get(REF_FLAGS));
      assertEquals(5.0, sqs.getFloat(REF_BOOST), 0);
      assertEquals(0, sqs.get("fuzzy_prefix_length"));
      assertFalse((Boolean) sqs.get(REF_ANALYZE_WILDCARD));
      assertTrue((Boolean) sqs.get(REF_FUZZY_TRANSPOS));
      assertTrue((Boolean) sqs.get(REF_SYNONYMS_PHASE));
    }
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithNoFlag_WithListOfOneValue() {
    String fieldName = "institution";
    List<String> values = new ArrayList<>();
    values.add("TRIBUNAL_ADMINISTATIF");
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(fieldName, values, Operator.Or);
    assertTrue(qb.isSimpleQueryString());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject sqs = obj.getJSONObject(REF_SQS);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, sqs);
    assertEquals("or", sqs.getString(REF_DEFAULT_OPERATOR));
    assertEquals(values.getFirst(), sqs.get(REF_QUERY));
    assertEquals("NONE", sqs.get(REF_FLAGS));
    assertEquals(5.0, sqs.getFloat(REF_BOOST), 0);
    assertEquals(0, sqs.get("fuzzy_prefix_length"));
    assertFalse((Boolean) sqs.get(REF_ANALYZE_WILDCARD));
    assertTrue((Boolean) sqs.get(REF_FUZZY_TRANSPOS));
    assertTrue((Boolean) sqs.get(REF_SYNONYMS_PHASE));
    JSONArray fields = sqs.getJSONArray("fields");
    assertNotNull(fields);
    for (int i = 0; i < fields.length(); i++) {
      assertEquals(fieldName + "^" + sqs.get(REF_BOOST), fields.get(i));
    }
  }

  @Test
  public void testBuildDatePeriodCriteria() throws ParseException {
    String fieldName = "dateEdition";
    DatePeriod datePeriod = new DatePeriod();
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    Date start = sdf.parse("31/12/2001");
    Date end = sdf.parse("31/12/2019");
    datePeriod.setStart(start);
    datePeriod.setEnd(end);

    Query qb = QueryBuilderUtils.buildDatePeriodCriteria(datePeriod, fieldName);
    assertTrue(qb.isRange());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject dateEditionBlock = obj.getJSONObject("range").getJSONObject(fieldName);
    assertNotNull(dateEditionBlock);
    assertEquals("2020-01-01T00:00:00.000+0000", dateEditionBlock.get("lt"));
    assertEquals("2001-12-31T00:00:00.000+0000", dateEditionBlock.get("gte"));
    assertEquals(1.0, dateEditionBlock.get(REF_BOOST));
  }

  @Test
  public void testShouldMultiTerm_WithFieldName() {
    String fieldName = "name";
    List<String> values = new ArrayList<>();
    values.add("LEGIARTI000006199729.xml");
    values.add("LEGIARTI000006199774.xml");

    Query qb = QueryBuilderUtils.shouldMultiTerm(fieldName, values);

    assertTrue(qb.isTerms());

    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    assertEquals(1.0, obj.getJSONObject(REF_TERMS).getFloat(REF_BOOST), 0);
    JSONArray name = obj.getJSONObject(REF_TERMS).getJSONArray(fieldName);
    assertNotNull(name);
    assertEquals(2, name.length());
    for (int i = 0; i < name.length(); i++) {
      assertEquals(values.get(i), name.get(i));
    }
  }

  @Test
  public void testShouldMultiTerm_WithNullFieldName() {
    String fieldName = null;
    List<String> values = new ArrayList<>();
    values.add("LEGIARTI000006199729");
    values.add("LEGIARTI000006199774");

    Query qb = QueryBuilderUtils.shouldMultiTerm(fieldName, values);
    assertTrue(qb.isMatchAll());

    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
  }


  @Test
  public void testbuildBoolMustNot_with_queryBuilder() {
    String fieldName = null;
    List<String> values = new ArrayList<>();
    values.add("LEGIARTI000006199729");
    values.add("LEGIARTI000006199774");

    Query qb = QueryBuilderUtils.shouldMultiTerm(fieldName, values);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    BoolQuery.Builder resultQb = QueryBuilderUtils.buildBoolMustNot(qb);
    assertNotNull(M_REQUEST_NULL, resultQb);
    JSONObject obj = QueryBuilderUtils.convertToJson(resultQb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject boolJsonObject = obj.getJSONObject(REF_BOOL);
    assertNotNull(boolJsonObject);
    JSONArray mustNotArray = boolJsonObject.getJSONArray(REF_MUST_NOT);
    assertNotNull(mustNotArray);
    assertEquals(1,mustNotArray.length());
  }

  @Test
  public void testBuildAllWordsQuery() {
    String field = "dateModification";
    CritereDTO critere = buildCritereDTO(Operateur.ET, 1, "soins", TypeRecherche.EXACTE, true);
    Map<String, Float> fields = new HashMap<>();
    fields.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(), EsField.RAISON_SOCIALE_SEARCH.getWeight());
    FunctionScoreQuery.Builder qb = QueryBuilderUtils.buildAllWordsQuery(critere, fields, Operator.And, field);

    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb.build()._toQuery());
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject queryBlock = obj.getJSONObject("function_score").getJSONObject(REF_QUERY);
    assertNotNull(queryBlock);
    JSONArray arrayOfShould = queryBlock.getJSONObject(REF_BOOL).getJSONArray(REF_SHOULD);
    assertNotNull(arrayOfShould);
    for (int i = 0; i < arrayOfShould.length(); i++) {
      assertNotNull(arrayOfShould.get(i));
    }
  }

  /**
   * cette méthode à pour objectif principal de tester les numéros d'articles à travers à création de requête via buildAllWordsQuery
   */
  @Test
  public void testBuildAllWordsQueryApplyCharFilterAndEscapeSpecialCharacters() {
    String field = "dateModification";
    //numéro d'article avec troncature l41* => doit rester l41* après création de la requête
    CritereDTO critereWithWildCards = buildCritereDTO(Operateur.ET, 0, "l41*", TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP, false);
    String expectedValueWithWildCards = "l41*";
    //numéro d'article avec troncature L. 210-* => doit devenir L210-* après création de la requête
    CritereDTO critereWithWildCardsL = buildCritereDTO(Operateur.ET, 0, "L. 210-*", TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP, false);
    String expectedValueWithWildCardsL = "L210\\-*";
    // numéro d'article 1378 nonies => doit rester 1378 nonies après création de la requête
    CritereDTO critereNonies = buildCritereDTO(Operateur.ET, 0, "1378 nonies",TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP, false);
    String expectedValueNonies = "1378 nonies";
    //numéro d'article sans troncature L. 210-6 => doit devenir L210-6 après création de la requête
    CritereDTO critereWithoutWildCards = buildCritereDTO(Operateur.ET, 0, "L. 210-6", TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP, false);
    // les numéros qui comportent L. 210-6 sont normalisé vers L210-6
    String expectedValueWithoutWildCards = "L210-6";
    Map<String, Float> fieldsRaisonSocial = new HashMap<>();
    fieldsRaisonSocial.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(), EsField.RAISON_SOCIALE_SEARCH.getWeight());
    Map<String, Float> fieldsNumArticle = new HashMap<>();
    fieldsNumArticle.put(EsField.ARTICLES_NUM.getEsFieldName(), EsField.ARTICLES_NUM.getWeight());
    FunctionScoreQuery.Builder qbWithWildcards = QueryBuilderUtils.buildAllWordsQuery(critereWithWildCards, fieldsRaisonSocial, Operator.And, field);
    FunctionScoreQuery.Builder qbWithWildcardsL = QueryBuilderUtils.buildAllWordsQuery(critereWithWildCardsL, fieldsRaisonSocial, Operator.And, field);
    FunctionScoreQuery.Builder qbWithoutWildcards = QueryBuilderUtils.buildAllWordsQuery(critereWithoutWildCards, fieldsRaisonSocial, Operator.And, field);
    FunctionScoreQuery.Builder qbWithoutWildcardsNoniesNumArticleTargetType = QueryBuilderUtils.buildAllWordsQuery(critereNonies, fieldsNumArticle, Operator.And, field);

    // test for querybuilder with wildcards not sanitized, please refer to QueryParcerUtil.escapeSpecialCharacters and QueryBuilderUtils.applyCharFilter to see conditions
    assertNotNull(M_REQUEST_NULL, qbWithWildcards);
    JSONObject obj = QueryBuilderUtils.convertToJson(qbWithWildcards.build()._toQuery());
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject queryBlock = obj.getJSONObject("function_score").getJSONObject(REF_QUERY);
    assertNotNull(queryBlock);
    JSONArray arrayOfMust = queryBlock.getJSONObject(REF_BOOL).getJSONArray(REF_MUST);
    JSONObject obj2 = (JSONObject) arrayOfMust.get(0);
    JSONObject queryStringWithWildcards = obj2.getJSONObject("query_string");
    String valueWithWildcards = (String) queryStringWithWildcards.get(REF_QUERY);
    assertEquals(expectedValueWithWildCards, valueWithWildcards);

    // test for querybuilder with wildcards but sanitized
    assertNotNull(M_REQUEST_NULL, qbWithWildcardsL);
    JSONObject objWithWildcardsL = QueryBuilderUtils.convertToJson(qbWithWildcardsL.build()._toQuery());
    assertNotNull(M_GENERATED_JSON, objWithWildcardsL);
    JSONObject queryBlockWithWildcardsL = objWithWildcardsL.getJSONObject("function_score").getJSONObject(REF_QUERY);
    assertNotNull(queryBlockWithWildcardsL);
    JSONArray arrayOfMustWithWildcardsL = queryBlockWithWildcardsL.getJSONObject(REF_BOOL).getJSONArray(REF_MUST);
    JSONObject obj2WithWildcardsL = (JSONObject) arrayOfMustWithWildcardsL.get(0);
    JSONObject queryStringWithWildcardsL = obj2WithWildcardsL.getJSONObject("query_string");
    String valueWithWildcardsL = (String) queryStringWithWildcardsL.get(REF_QUERY);
    assertEquals(expectedValueWithWildCardsL, valueWithWildcardsL);

    // test for querybuilder 1378 nonies and targetType is Article_num and at the end we must preserve 1378 nonies
    assertNotNull(M_REQUEST_NULL, qbWithoutWildcardsNoniesNumArticleTargetType);
    JSONObject objWithoutWildcardsNoniesNumArticleTargetType = QueryBuilderUtils.convertToJson(qbWithoutWildcardsNoniesNumArticleTargetType.build()._toQuery());
    assertNotNull(M_GENERATED_JSON, objWithoutWildcardsNoniesNumArticleTargetType);
    JSONObject queryBlockWithoutWildcardsNoniesNumArticleTargetType = objWithoutWildcardsNoniesNumArticleTargetType.getJSONObject("function_score").getJSONObject(REF_QUERY);
    assertNotNull(queryBlockWithoutWildcardsNoniesNumArticleTargetType);
    JSONArray arrayOfMustWithoutWildcardsNoniesNumArticleTargetType = queryBlockWithoutWildcardsNoniesNumArticleTargetType.getJSONObject(REF_BOOL).getJSONArray(REF_MUST);
    JSONObject obj2WithoutWildcardsNoniesNumArticleTargetType = (JSONObject) arrayOfMustWithoutWildcardsNoniesNumArticleTargetType.get(0);
    JSONObject simpleQueryStringWithoutWildcardsNoniesNumArticleTargetType = obj2WithoutWildcardsNoniesNumArticleTargetType.getJSONObject("simple_query_string");
    String valueWithoutWildcardsNoniesNumArticleTargetType = (String) simpleQueryStringWithoutWildcardsNoniesNumArticleTargetType.get(REF_QUERY);
    assertEquals(expectedValueNonies, valueWithoutWildcardsNoniesNumArticleTargetType);

    //test for querybuilder without wildcards
    assertNotNull(M_REQUEST_NULL, qbWithoutWildcards);
    JSONObject objWithoutWildcards = QueryBuilderUtils.convertToJson(qbWithoutWildcards.build()._toQuery());
    assertNotNull(M_GENERATED_JSON, objWithoutWildcards);
    JSONObject queryBlockWithoutWildcards = objWithoutWildcards.getJSONObject("function_score").getJSONObject(REF_QUERY);
    assertNotNull(queryBlockWithoutWildcards);
    JSONArray arrayOfMustWithoutWildcards = queryBlockWithoutWildcards.getJSONObject(REF_BOOL).getJSONArray(REF_MUST);
    JSONObject obj1 = (JSONObject) arrayOfMustWithoutWildcards.get(0);
    JSONObject queryStringWithoutWildcards = obj1.getJSONObject("simple_query_string");
    String valueWithouWildcards = (String) queryStringWithoutWildcards.get(REF_QUERY);
    assertEquals(expectedValueWithoutWildCards, valueWithouWildcards);

  }

  @Test
  public void testForceSanitize() {
    String sanitizedString = QueryBuilderUtils.forceSanitize("\"Aéroports de Paris\"", Boolean.TRUE);

    assertTrue(M_NULL_OU_VIDE, StringUtils.isNotBlank(sanitizedString));
    assertEquals("\"Aéroports de Paris\"", sanitizedString);
  }

  @Test
  public void testSanitize() throws IOException {
    String sanitizedString = QueryBuilderUtils.sanitize("\"Aéroports de Paris\"", Boolean.TRUE);

    assertTrue(M_NULL_OU_VIDE, StringUtils.isNotBlank(sanitizedString));
    assertEquals("\"Aéroports de Paris\"", sanitizedString);
  }

  @Test
  public void testSanitize_WithSpecialCharacterAtTheEnd() throws IOException {
    String sanitizedString = QueryBuilderUtils.sanitize("\"Aéroports de Paris !\"", Boolean.TRUE);

    assertTrue(M_NULL_OU_VIDE, StringUtils.isNotBlank(sanitizedString));
    assertEquals("\"Aéroports de Paris !\"", sanitizedString);
  }

  @Test
  public void testSanitize_WithSpecialCharacterInString() throws IOException {
    String sanitizedString = QueryBuilderUtils.sanitize("\"Article ! L-234\"", Boolean.TRUE);

    assertTrue(M_NULL_OU_VIDE, StringUtils.isNotBlank(sanitizedString));
    assertEquals("\"Article L-234\"", sanitizedString);
  }

  @Test
  public void testBuildShouldMatchesAllWordsQuery() {
    String[] values = new String[] { "/eli/arrete/2018/2/2/PRMG1804159A/jo/texte" };
    String field = "idEli";
    Query qb = QueryBuilderUtils.buildShouldMatchesAllWordsQuery(values, field);
    assertTrue(qb.isBool());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    assertEquals("1", obj.getJSONObject(REF_BOOL).get(REF_MINIMUM_SHOULD_MATCH));
    assertEquals(1.0, obj.getJSONObject(REF_BOOL).getFloat(REF_BOOST), 0);
    JSONArray shouldBlock = obj.getJSONObject(REF_BOOL).getJSONArray(REF_SHOULD);
    assertEquals(1, shouldBlock.length());
    for (int i = 0; i < shouldBlock.length(); i++) {
      JSONObject matchBlock = ((JSONObject) shouldBlock.get(i)).getJSONObject(REF_MATCH);
      assertNotNull(M_NULL_EXTRACTED_BLOCK, matchBlock);
      JSONObject fieldBlock = matchBlock.getJSONObject(field);
      assertNotNull(M_NULL_EXTRACTED_BLOCK, fieldBlock);
      assertTrue((Boolean) fieldBlock.get(REF_SYNONYMS_PHASE));
      assertEquals(values[i], fieldBlock.getString(REF_QUERY));
      assertEquals("none", fieldBlock.getString(REF_ZERO_TERM_QUERY));
      assertTrue((Boolean) fieldBlock.get(REF_FUZZY_TRANSPOS));
      assertEquals(1.0, fieldBlock.getFloat(REF_BOOST), 0);
      assertEquals(0, fieldBlock.get(REF_PREFIX_LENGTH));
      assertEquals("and", fieldBlock.get(REF_OPERATOR));
      assertEquals(50, fieldBlock.get(REF_MAX_EXPANSIONS));
      assertFalse((Boolean) fieldBlock.get(REF_LENIENT));
    }
  }

  @Test
  public void testBuildShouldMatchesAllWordsQuery_WithEmptyArray() {
    String[] values = new String[] {};
    String field = "idEli";
    Query qb = QueryBuilderUtils.buildShouldMatchesAllWordsQuery(values, field);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject ma = obj.getJSONObject(REF_MATCH_ALL);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, ma);
  }

  @Test
  public void testBuildTermsCriteria() {
    String field = "name";
    List<String> values = new ArrayList<>();
    values.add("LEGIARTI000006199729.xml");
    values.add("LEGIARTI000006199774.xml");
    Query qb = QueryBuilderUtils.buildTermsCriteria(values, field);

    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject termsBlock = obj.getJSONObject(REF_TERMS);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, termsBlock);
    JSONArray fieldBlock = termsBlock.getJSONArray(REF_NAME);
    assertEquals(2, fieldBlock.length());
    for (int i = 0; i < fieldBlock.length(); i++) {
      assertEquals(values.get(i), fieldBlock.get(i));
    }
  }

  @Test
  public void testBuildTermsCriteria_WithEmptyList() {
    String field = "name";
    List<String> values = new ArrayList<>();
    Query qb = QueryBuilderUtils.buildTermsCriteria(values, field);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject ma = obj.getJSONObject(REF_MATCH_ALL);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, ma);
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithCommonsFlag() {
    String field = "name";
    String searchValue = "LEGIARTI000006199729.xml";
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(field, searchValue, Operator.Or);
    assertTrue(qb.isSimpleQueryString());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject sqs = obj.getJSONObject(REF_SQS);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, sqs);
    assertEquals("or", sqs.getString(REF_DEFAULT_OPERATOR));
    assertEquals(searchValue, sqs.get(REF_QUERY));
    assertEquals(1.0, sqs.getFloat(REF_BOOST), 0);
    assertFalse((Boolean) sqs.get(REF_ANALYZE_WILDCARD));
    assertTrue((Boolean) sqs.get(REF_FUZZY_TRANSPOS));
    assertTrue((Boolean) sqs.get(REF_SYNONYMS_PHASE));
    JSONArray fields = sqs.getJSONArray("fields");
    assertNotNull(fields);
    for (int i = 0; i < fields.length(); i++) {
      assertEquals(fields.get(i), field + "^" + sqs.get(REF_BOOST));
    }
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithCommonsFlag_WithNoSearchValue() {
    String field = "name";
    String searchValue = null;
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(field, searchValue, Operator.Or);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject ma = obj.getJSONObject(REF_MATCH_ALL);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, ma);
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithCommonsFlag_WithListOfField() {
    List<String> listOfFields = new ArrayList<>();
    listOfFields.add("idEli");
    listOfFields.add("idAlias");
    String searchValue = "/eli/arrete/2018/2/2/PRMG1804159A/jo/texte";
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(listOfFields, searchValue, Operator.Or);
    assertTrue(qb.isSimpleQueryString());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject sqs = obj.getJSONObject(REF_SQS);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, sqs);
    assertEquals("or", sqs.getString(REF_DEFAULT_OPERATOR));
    assertEquals(searchValue, sqs.get(REF_QUERY));
    assertEquals(1.0, sqs.getFloat(REF_BOOST), 0);
    assertFalse((Boolean) sqs.get(REF_ANALYZE_WILDCARD));
    assertTrue((Boolean) sqs.get(REF_FUZZY_TRANSPOS));
    assertTrue((Boolean) sqs.get(REF_SYNONYMS_PHASE));
    JSONArray fields = sqs.getJSONArray("fields");
    assertNotNull(fields);
    for (int i = 0; i < fields.length(); i++) {
      assertEquals(listOfFields.get(i) + "^" + sqs.get(REF_BOOST), fields.get(i));
    }
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithCommonsFlag__WithListOfFieldAndNoSearchValue() {
    List<String> listOfFields = new ArrayList<>();
    listOfFields.add("idEli");
    listOfFields.add("idAlias");
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(listOfFields, null, Operator.Or);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject ma = obj.getJSONObject(REF_MATCH_ALL);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, ma);
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithCommonsFlag_WithMapOfFields() {
    String searchValue = "Fournisseur de l'Etat";
    Map<String, Float> fields = new HashMap<>();
    fields.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(), EsField.RAISON_SOCIALE_SEARCH.getWeight());
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(fields, searchValue, Operator.And,null);
    assertTrue(qb.isSimpleQueryString());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject sqs = obj.getJSONObject(REF_SQS);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, sqs);
    assertEquals("and", sqs.getString(REF_DEFAULT_OPERATOR));
    assertEquals(searchValue, sqs.get(REF_QUERY));
    assertEquals(1.0, sqs.getFloat(REF_BOOST), 0);
    assertFalse((Boolean) sqs.get(REF_ANALYZE_WILDCARD));
    assertTrue((Boolean) sqs.get(REF_FUZZY_TRANSPOS));
    assertTrue((Boolean) sqs.get(REF_SYNONYMS_PHASE));
  }

  @Test
  public void testBuildSimpleQueryStringQueryWithCommonsFlag_WithMapOfFieldsAndNoSearchValue() {
    String searchValue = null;
    Map<String, Float> fields = new HashMap<>();
    fields.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(), EsField.RAISON_SOCIALE_SEARCH.getWeight());
    Query qb = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(fields, searchValue, Operator.And,null);
    assertTrue(qb.isMatchAll());
    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb);
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject ma = obj.getJSONObject(REF_MATCH_ALL);
    assertNotNull(M_NULL_EXTRACTED_BLOCK, ma);
  }

  @Test
  public void testBuildQueryString() {
    CritereDTO dto = new CritereDTO();
    String toTest= "test test !";
    String escapedToTest = "test test \\!";
    String field = "numeroAffaire.search";
    float boost = 20f;
    dto.setValeur(toTest);

    QueryStringQuery.Builder qb = QueryBuilderUtils.buildQueryString(dto, field, boost, TargetType.NUM_AFFAIRE,null,null);

    assertNotNull(M_REQUEST_NULL, qb);
    JSONObject obj = QueryBuilderUtils.convertToJson(qb.build()._toQuery());
    assertNotNull(M_GENERATED_JSON, obj);
    JSONObject queryStringBlock = obj.getJSONObject("query_string");
    assertNotNull(queryStringBlock);
    assertEquals(escapedToTest, queryStringBlock.get("query"));
    assertEquals(field, queryStringBlock.get("default_field"));
    assertEquals("best_fields", queryStringBlock.get("type"));
    assertTrue((Boolean)queryStringBlock.get("allow_leading_wildcard"));
    assertTrue((Boolean)queryStringBlock.get("analyze_wildcard"));
    assertTrue((Boolean)queryStringBlock.get("fuzzy_transpositions"));
    assertEquals(20, queryStringBlock.getFloat("boost"), 0);


  }

  /**
   * <p>
   * Méthode permettant de construire un {@code CritereDTO}.
   * <p>
   *
   * @param operateur           Opérateur entre les sous-critères utilisé pour unE
   *                            action de recherche.
   * @param proximite           Proximité maximum entre les mots du champ valeur.
   * @param valeur              Mot ou expression recherché.
   * @param typeRecherche       Type de recherche effectué.
   * @param estCriterePrincipal {@code true} si critère principal, {@code false}
   *                            si sous-critère.
   * @return L'objet {@code CritereDTO} généré.
   */
  private CritereDTO buildCritereDTO(Operateur operateur, int proximite, String valeur, TypeRecherche typeRecherche,
                                     boolean estCriterePrincipal) {
    CritereDTO dto = new CritereDTO();
    dto.setOperateur(operateur);
    dto.setTypeRecherche(typeRecherche);
    dto.setValeur(valeur);
    if (estCriterePrincipal) {
      dto.setProximite(proximite);
      List<CritereDTO> listeCriteres = new ArrayList<>();
      listeCriteres.add(buildCritereDTO(Operateur.ET, 0, "soins", TypeRecherche.UN_DES_MOTS, false));
      listeCriteres.add(buildCritereDTO(Operateur.OU, 0, "fonction publique",
        TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP, false));
      dto.setCriteres(listeCriteres);
    }
    return dto;
  }
}
