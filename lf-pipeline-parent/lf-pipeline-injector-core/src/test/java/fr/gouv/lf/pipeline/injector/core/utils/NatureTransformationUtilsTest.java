package fr.gouv.lf.pipeline.injector.core.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/**
 * Classe de tests pour {@link NatureTransformationUtils}.
 *
 * @author Sopra-Steria.
 */
public class NatureTransformationUtilsTest {

  private final static List<String> LIST_LOIS = Arrays.asList("LOI_CONSTIT", "LOI_ORGANIQUE","LOI_PROGRAMME");

  @Test
  public void testTransformNatureLoiLoda() {
    LIST_LOIS.forEach(loi -> assertsOnResult(NatureTransformationUtils.transformNatureLoiLoda(loi), "LOI"));
  }

  @Test
  public void testTransformNatureCnil() {
    String decisionType = NatureTransformationUtils.transformNatureCnil("DECISION");
    assertsOnResult(decisionType, "Décision");
    String deliberationType = NatureTransformationUtils.transformNatureCnil("DELIBERATION");
    assertsOnResult(deliberationType, "Délibération");
  }

  @Test
  public void testTransformNatureDelibCnil() {
    String xmlNatureDelib = "NORME_SIMPLIFIEE";
    assertsOnResult("Norme simplifiee", NatureTransformationUtils.transformNatureDelibCnil(xmlNatureDelib));
  }

  private void assertsOnResult(String computedResult, String expectedResult) {
    assertNotNull("La valeur générée est nulle.", computedResult);
    assertEquals(expectedResult, computedResult);
  }
}
