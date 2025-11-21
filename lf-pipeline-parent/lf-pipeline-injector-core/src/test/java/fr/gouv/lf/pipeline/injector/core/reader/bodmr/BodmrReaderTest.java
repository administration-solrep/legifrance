package fr.gouv.lf.pipeline.injector.core.reader.bodmr;

import fr.gouv.lf.pipeline.injector.core.generated.bodmr.BDMRTextes;
import fr.gouv.lf.pipeline.injector.core.generated.bodmr.TTexteBDMR;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;


/**
 * Classe de tests pour {@link BodmrReader}.
 *
 * @author Sopra-Steria.
 */
public class BodmrReaderTest {

  private static final String PATH_XML_BODMR = "src/test/resources/bodmr/bdmr_20210319_0002_0001.xml";

  private BodmrReader reader;
  private BDMRTextes result;

  @Test
  public void testUnmarshaller() throws IOException {
    this.result =  doActions(PATH_XML_BODMR);
    assertNotNull("Le résultat généré est nul.", this.result);
    TTexteBDMR texteBDMR = this.result.getTexteBDMR();
    assertNotNull("Le résultat généré pour texteBDMR est nul.", texteBDMR);
    assertEquals("20210319", texteBDMR.getDateBDMR());
    assertEquals("BDMR", texteBDMR.getBDMR().value());
    assertEquals(2, texteBDMR.getNumeroBDMR());
    assertEquals("bdmr_20210319_0002_0001.pdf", texteBDMR.getPdfJoint());
  }




  /**
   * Methode permettant de faire des actions avant lancement des tests (i.e serialisation du fichier XML).
   *
   * @param filePath Chemin du fichier XML cible.
   * @throws IOException
   */
  private BDMRTextes doActions(String filePath) throws IOException {
    this.reader = new BodmrReader();
    File xmlFile = new File(filePath);
    assertTrue("Le fichier XML cible n'existe pas.", xmlFile.exists());
    return this.reader.unmarshaller(FileUtils.readFileToString(xmlFile, "UTF-8"));
  }

  /**
   * Methode permettant d'indiquer si une donnee est vide ou non.
   *
   * @param data Donnee cible.
   * @return {@true} si la donnee est valide, {@code false} sinon.
   */
  private boolean isValid(String data) {
    return StringUtils.isNotEmpty(data);
  }

}
