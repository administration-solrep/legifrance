package fr.gouv.lf.search.builder.jufi;

import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonpUtils;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.jufi.JufiConfiguration;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

import static co.elastic.clients.json.SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS;
import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link JufiFilterBuilder}.
 *
 * @author Sopra-Steria.
 */
public class JufiFilterBuilderTest {

  JufiFilterBuilder jufiFilterBuilder;

  @Before
  public void setUp() {
    FondConfiguration jufiConfiguration = new JufiConfiguration();
    this.jufiFilterBuilder = new JufiFilterBuilder(jufiConfiguration);
  }

  @Test
  public void testBuildESFilterRequest_withNumeroDecision() {
    this.jufiFilterBuilder.withFilter(buildFiltreDTO(JufiFacet.NUMERO_DECISION.name(), List.of("57805")));
    checkQueryString(this.jufiFilterBuilder.buildESFilterRequest(), JufiFacet.NUMERO_DECISION);
  }

  @Test
  public void testBuildESFilterRequest_withJuridiction() {
    this.jufiFilterBuilder.withFilter(buildFiltreDTO(JufiFacet.JURIDICTION_NATURE.name(),
      List.of(Juridictions.COURS_DE_DISCIPLINE.name())));
    checkQueryString(this.jufiFilterBuilder.buildESFilterRequest(), JufiFacet.JURIDICTION_NATURE);
  }

  @Test
  public void testBuildESFilterRequest_withPublication() {
    this.jufiFilterBuilder.withFilter(buildFiltreDTO(JufiFacet.PUBLICATION_RECUEIL.name(),
      List.of(PublicationRecueil.NON_PUBLIE.name())));
    checkQueryString(this.jufiFilterBuilder.buildESFilterRequest(), JufiFacet.PUBLICATION_RECUEIL);
  }

  @Test
  public void testBuildESFilterRequest_withDateDecision() {
    this.jufiFilterBuilder
      .withFilter(buildFiltreDTO(JufiFacet.DATE_DECISION.name(), List.of("28/12/2019 -> 29/12/2019")));
    checkQueryString(this.jufiFilterBuilder.buildESFilterRequest(), JufiFacet.DATE_DECISION);
  }

  private void checkQueryString(Query queryBuilder, JufiFacet jufiFacet) {
    assertNotNull(queryBuilder);
    JSONObject obj = convertToJson(queryBuilder);
    assertNotNull("L'objet JSON généré est nul.", obj);
    if (JufiFacet.DATE_DECISION.equals(jufiFacet)) {
      checkQueryStringDateDecision(obj);
    } else if (JufiFacet.PUBLICATION_RECUEIL.equals(jufiFacet)) {
      checkQueryStringPublication(obj);
    } else if (JufiFacet.JURIDICTION_NATURE.equals(jufiFacet)) {
      checkQueryStringJuridiction(obj);
    } else if (JufiFacet.NUMERO_DECISION.equals(jufiFacet)) {
      checkQueryStringNumeroDecision(obj);
    }

  }

  private void checkQueryStringDateDecision(JSONObject obj) {
    JSONObject dateTexteBlock = obj.getJSONObject("range").getJSONObject("dateTexte");
    assertNotNull("Le bloc dateTexteBlock est nul.", dateTexteBlock);
    assertTrue("Le paramètre from est nul ou vide.", StringUtils.isNotEmpty(dateTexteBlock.get("gte").toString()));
    assertTrue("Le paramètre to est nul ou vide.", StringUtils.isNotEmpty(dateTexteBlock.get("lt").toString()));
  }

  private void checkQueryStringNumeroDecision(JSONObject obj) {
    JSONArray shouldArray = obj.getJSONObject("bool").getJSONArray("should");
    assertEquals("1", obj.getJSONObject("bool").get("minimum_should_match"));
    assertNotNull("Le tableau de should est nul.", shouldArray);
    assertEquals(1, shouldArray.length());
    for(int i = 0; i < shouldArray.length(); i++) {
      JSONObject queryStringBlock = (JSONObject) shouldArray.get(i);
      JSONObject qs = queryStringBlock.getJSONObject("query_string");
      assertNotNull("Pas d'éléments liés à une query_string.", qs);
      assertNotNull("Le tableau de should ne contient pas de bloc query_string.", queryStringBlock);
      assertEquals("57805", qs.get("query"));
      assertEquals("num.search", qs.get("default_field"));
      assertEquals(Operator.Or.toString().toLowerCase(), qs.get("default_operator"));
      assertTrue("Le paramètre allow_leading_wildcard est à false.",
        Boolean.parseBoolean(qs.get("allow_leading_wildcard").toString()));
      assertTrue("Le paramètre analyze_wildcard est à false.",
        Boolean.parseBoolean(qs.get("analyze_wildcard").toString()));
      assertTrue("Le paramètre fuzzy_transpositions est à false.",
        Boolean.parseBoolean(qs.get("fuzzy_transpositions").toString()));
    }
  }

  private void checkQueryStringJuridiction(JSONObject obj) {
    JSONObject globalBoolBlock = obj.getJSONObject("bool");
    assertEquals("1", globalBoolBlock.get("minimum_should_match").toString());
    org.json.JSONArray shouldArray = globalBoolBlock.getJSONArray("should");
    assertNotNull("Le tableau de should est nul.", shouldArray);
    assertEquals(1, shouldArray.length());
    for(int i = 0; i < shouldArray.length(); i++) {
      JSONObject boolBlock = (JSONObject) shouldArray.get(i);
      assertNotNull("Le tableau de should ne contient pas de bloc bool.", boolBlock);
      org.json.JSONArray mustArray = boolBlock.getJSONObject("bool").getJSONArray("must");
      assertNotNull("Le tableau de must est nul.", mustArray);
      assertEquals(1, mustArray.length());
      for(int j = 0; j < mustArray.length(); j++) {
        JSONObject termBlock = (JSONObject) mustArray.get(i);
        assertNotNull("Le tableau de must ne contient pas de bloc term.", termBlock);
        assertEquals(Juridictions.COURS_DE_DISCIPLINE.name(), termBlock.getJSONObject("term").getJSONObject("natureJuridiction").get("value"));
      }
    }
  }

  private void checkQueryStringPublication(JSONObject obj) {
    org.json.JSONArray shouldArray = obj.getJSONObject("bool").getJSONArray("should");
    assertNotNull("Le tableau de should est nul.", shouldArray);
    assertEquals(1, shouldArray.length());
    for (int i = 0; i < shouldArray.length(); i++) {
      JSONObject termBlock = (JSONObject) shouldArray.get(i);
      assertNotNull("Le tableau de should ne contient pas de bloc term.", termBlock);
      JSONObject publicationBlock = termBlock.getJSONObject("term").getJSONObject("publicationRecueil");
      assertNotNull("Le termBlock ne contient pas de bloc publicationRecueil.", publicationBlock);
      assertEquals("C", publicationBlock.get("value"));
    }
  }

  private JSONObject convertToJson(Query qb) {
    if (qb != null) {
      return new JSONObject(JsonpUtils.toJsonString(qb, INSTANCE_REJECT_UNKNOWN_FIELDS));
    }
    return null;
  }

  private FiltreDTO buildFiltreDTO(String facetName, List<String> values) {
    FiltreDTO filtreDTO = new FiltreDTO();
    filtreDTO.setFacette(facetName);
    if (JufiFacet.NUMERO_DECISION.name().equals(facetName)
      || JufiFacet.PUBLICATION_RECUEIL.name().equals(facetName)) {
      filtreDTO.setValeurs(values);
    } else if (JufiFacet.JURIDICTION_NATURE.name().equals(facetName)) {
      values.forEach(value -> filtreDTO.setMultiValeurs(Map.of(value, List.of())));
    } else if (JufiFacet.DATE_DECISION.name().equals(facetName)) {
      String interval = values.getFirst();
      DatePeriod dp = new DatePeriod(interval);
      filtreDTO.setDates(dp);
    }
    return filtreDTO;
  }
}
