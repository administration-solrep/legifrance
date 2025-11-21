package fr.gouv.lf.pipeline.injector.core.reader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.Test;

import fr.gouv.lf.pipeline.injector.model.StructureXml;


/**
 * Classe de tests pour {@link ArticleReader}.
 *
 * @author Sopra-Steria.
 *
 */

public class StructureReaderTest {

  private static final String BASE = "src/test/resources/image_stock/platform/data/files/XML";
  private static final String XML_PATH1 = "texte/version/LEGI/TEXT/00/00/06/07/39/LEGITEXT000006073984.xml";
  private static final String XML_PATH2 = "texte/version/KALI/TEXT/00/00/30/48/29/KALITEXT000030482905.xml";
  private static final String FULL_PATH_LEGITEXT = BASE + File.separator + XML_PATH1;
  private static final String FULL_PATH_KALITEXT = BASE + File.separator + XML_PATH2;


  @Test
  public void testStructureReaderOnKaliText() {
    assertTrue("Le fichier "+ FULL_PATH_KALITEXT +" n'existe pas.", new File(FULL_PATH_KALITEXT).exists());
    StructureReader reader = new StructureReader();
    StructureXml structureXml = reader.process(FULL_PATH_KALITEXT);
    assertNotNull("L'objet structureXml généré est nul.", structureXml);
  }

  @Test
  public void testManageCharacters_File6() {
    assertTrue("Le fichier 1 n'existe pas.", new File(FULL_PATH_LEGITEXT).exists());
    StructureReader reader = new StructureReader();
    StructureXml text = reader.process(FULL_PATH_LEGITEXT);
    assertNotNull("Le texte généré est nul.", text);
    assertEquals("LEGITEXT000006073984", text.getId());
    assertEquals("CASSURAL", text.getAncienId());
    assertEquals("LEGI",text.getOrigine());
    assertEquals("CODE",text.getNature());
    assertEquals("LEGITEXT000006073984",text.getCid());
    assertEquals("texte/struct/LEGI/TEXT/00/00/06/07/39/LEGITEXT000006073984.xml",text.getUrl());
    assertFalse(text.getLiensSection().isEmpty());
    assertFalse(text.getVersions().isEmpty());
  }


}
