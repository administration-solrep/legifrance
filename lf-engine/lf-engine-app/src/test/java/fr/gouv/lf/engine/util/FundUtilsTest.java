package fr.gouv.lf.engine.util;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonpUtils;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;

import static co.elastic.clients.json.SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS;
import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link FundUtils}.
 *
 * @author Sopra-Steria.
 */
public class FundUtilsTest {

  @Test
  public void testIsValidPdfMetadata() {
    PdfMetadata validPdfMetadata = new PdfMetadata();
    validPdfMetadata.setDisplaySize("2 Mo");
    validPdfMetadata.setPathToFile("/stock_pipeline/XML/LEGI/");
    PdfMetadata invalidPdfMetadata = new PdfMetadata();
    assertTrue("Le résultat doit valoir true pour un PDF valide.", FundUtils.isValidPdfMetadata(validPdfMetadata));
    assertFalse("Le résultat doit valoir false pour un PDF invalide.",
        FundUtils.isValidPdfMetadata(invalidPdfMetadata));
    assertFalse("Le résultat doit valoir false pour un PDF null.", FundUtils.isValidPdfMetadata(null));
  }

  @Test
  public void testAddMustToQuery() {
    BoolQuery.Builder query = new BoolQuery.Builder();
    FundUtils.addMustToQuery(Arrays.asList("1527", "2658"), "idccs", query);
    assertNotNull("La must query est nulle.", query);
    JSONObject jsonObject = convertToJson(query.build()._toQuery());
    assertNotNull("L'objet JSON généré est nul.", jsonObject);
    JSONArray mustBlock = jsonObject.getJSONObject("bool").getJSONArray("must");
    assertNotNull("Le bloc must est nul.", mustBlock);
    assertEquals(1, mustBlock.length());
    for (int i = 0; i < mustBlock.length(); i++) {
      JSONObject elementOfBlock = (JSONObject) mustBlock.get(i);
      JSONArray shouldBlock = elementOfBlock.getJSONObject("bool").getJSONArray("should");
      assertNotNull("Le bloc should est nul.", shouldBlock);
      assertEquals(2, shouldBlock.length());
      for (int j = 0; j < shouldBlock.length(); j++) {
        JSONObject termBlock = (JSONObject) shouldBlock.get(j);
        assertNotNull("Le bloc term est nul.", termBlock);
        assertEquals(1.0, termBlock.getJSONObject("term").getJSONObject("idccs").getFloat("boost"), 0);
        String extractValue = (String) termBlock.getJSONObject("term").getJSONObject("idccs").get("value");
        assertTrue("La valeur d'idcc est nulle.", StringUtils.isNotEmpty(extractValue));
      }
    }
  }

  /**
   * Methode permettant de convertir une string en objet JSON.
   *
   * @param qb QueryBuilder genere.
   * @return Objet JSON.
   */
  private JSONObject convertToJson(Query qb) {
    if (qb != null) {
      return new JSONObject(JsonpUtils.toJsonString(qb, INSTANCE_REJECT_UNKNOWN_FIELDS));
    }
    return null;
  }
}
