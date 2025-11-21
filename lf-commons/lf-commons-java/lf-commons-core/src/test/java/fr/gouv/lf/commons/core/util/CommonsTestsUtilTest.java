package fr.gouv.lf.commons.core.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.Properties;

import org.junit.Test;

/**
 * Classe de tests pour la classe utilitaire CommonsTestsUtil.
 *
 * @author Sopra Stéria.
 *
 */
public class CommonsTestsUtilTest {

  @Test
  public void testGetPropertiesWithRealFile() throws IOException {
    Properties properties = CommonsTestsUtil.getProperties("fichierEx.properties", CommonsTestsUtilTest.class);
    assertNotNull("L'objet properties généré est nul.", properties);
    assertFalse("L'objet properties est vide.", properties.isEmpty());
    assertEquals("exValue", properties.getProperty("ex.key.prop"));
  }

  @Test
  public void testGetPropertiesWithFakeFile() throws IOException {
    Properties properties = CommonsTestsUtil.getProperties("fichierNonPresent.properties", CommonsTestsUtilTest.class);
    assertNotNull("L'objet properties généré est nul.", properties);
    assertTrue("L'objet properties est vide.", properties.isEmpty());
  }
}
