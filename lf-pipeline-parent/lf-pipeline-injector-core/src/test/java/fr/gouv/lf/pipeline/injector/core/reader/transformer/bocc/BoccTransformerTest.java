package fr.gouv.lf.pipeline.injector.core.reader.transformer.bocc;

import fr.gouv.lf.commons.core.enums.TypeDepartmentBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.PARUTIONJOBOCC;
import fr.gouv.lf.pipeline.injector.core.reader.bocc.BoccReader;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Before;
import org.junit.Test;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Classe de tests pour le transformer du BOCC {@link BoccTransformer}.
 *
 * @author Sopra-Steria.
 */
public class BoccTransformerTest {

  private static final String RESSOURCES_BOCC_PATH = "src/test/resources/bocc";
  private static final Path PATH_XML_BOCC_AFTER_2011 = Paths.get(RESSOURCES_BOCC_PATH, "CCO20170028.xml");
  private static final Path PATH_XML_BOCC_BEFORE_2011 = Paths.get(RESSOURCES_BOCC_PATH,"CCO20050001.xml");
  private static final Path PATH_XML_BOCC_WITH_ONLY_TRA =Paths.get(RESSOURCES_BOCC_PATH,"CCO20180034.xml");
  private static final Path PATH_XML_BOCC_WRONG_DATE =Paths.get(RESSOURCES_BOCC_PATH,"CCO20170002.xml");
  private static final Path PATH_XML_BOCC_WRONG_CHARACTERS =Paths.get(RESSOURCES_BOCC_PATH,"CCO20100001.xml");
  private static final Path PATH_XML_BOCC_WITH_NPE =Paths.get(RESSOURCES_BOCC_PATH,"CCO20180042.xml");
  private static final Path PATH_XML_BOCC_NO_PARUTION =Paths.get(RESSOURCES_BOCC_PATH,"CCO20189014.xml");

  private BoccReader reader;
  private PARUTIONJOBOCC mappedXml;

  @Before
  public void setUp() throws XMLStreamException {
    this.reader = new BoccReader();
  }

  @Test
  public void testTransformWithPost2011Xml() throws IOException {
    this.mappedXml = doSetUp(PATH_XML_BOCC_AFTER_2011);
    checkOnEsParutionBocc(false, 25, 25, false);
  }

  @Test
  public void testTransformWithAnte2011Xml() throws IOException {
    this.mappedXml = doSetUp(PATH_XML_BOCC_BEFORE_2011);
    checkOnEsParutionBocc(true, 8, 28, false);
  }

  @Test
  public void testTransformWithOnlyTraXml() throws IOException {
    this.mappedXml = doSetUp(PATH_XML_BOCC_WITH_ONLY_TRA);
    checkOnEsParutionBocc(false, 0, 34, false);
  }

  @Test
  public void testTransformWithWrongDate() throws IOException {
    this.mappedXml = doSetUp(PATH_XML_BOCC_WRONG_DATE);
    checkOnEsParutionBocc(false, 4, 27, false);
  }

  @Test
  public void testTransformWithWrongCharacters() throws IOException {
    this.mappedXml = doSetUp(PATH_XML_BOCC_WRONG_CHARACTERS);
    checkOnEsParutionBocc(true, 5, 29, false);
  }

  @Test
  public void testTransformWithWithNpe() throws IOException {
    this.mappedXml = doSetUp(PATH_XML_BOCC_WITH_NPE);
    checkOnEsParutionBocc(true, 0, 23, false);
  }

  @Test
  public void testTransformWithNoParution() throws IOException {
    this.mappedXml = doSetUp(PATH_XML_BOCC_NO_PARUTION);
    checkOnEsParutionBocc(true, 0, 1, true);
  }

  /**
   * Methode permettant d'effectuer des controles sur le mapping XML fait depuis un fichier XML cible.
   *
   * @param isBefore2011 Indique si le BOCC cible date d'avant ({@code true}) ou d'apres 2011 ({@code false}).
   * @param expectedNumberOfAgr Nombre attendu d'elements ayant comme emetteur le ministere de l'agriculture.
   * @param expectedNumberOfTra Nombre attendu d'elements ayant comme emetteur le ministere du travail.
   * @param isNotForParution {@true} s'il s'agit d'un texte de non parution, {@false} sinon.
   */
  private void checkOnEsParutionBocc(boolean isBefore2011, int expectedNumberOfAgr, int expectedNumberOfTra, boolean isNotForParution) {

    EsParutionBocc esParutionBocc = BoccTransformer.getInstance().transform(this.mappedXml);
    assertNotNull("L'objet esParutionBocc généré est nul.", esParutionBocc);

    // Verifications sur l'objet EsGlobalBocc genere.
    EsGlobalBocc esGlobalBocc = esParutionBocc.getGlobalBocc();
    assertNotNull("L'objet esGlobalBocc généré est nul.", esGlobalBocc);
    if(!isBefore2011) {
      assertTrue("Le bocc global ne contient pas de référence à un PDF.", StringUtils.isNotEmpty(esGlobalBocc.getFileName()));
    }
    assertTrue("Le numéro de parution est nul.", StringUtils.isNotEmpty(esGlobalBocc.getNumParution()));
    assertNotNull("La date de parution est nulle.", esGlobalBocc.getDateParution());

    // Verifications sur la liste EsTextsBocc generee.
    List<EsTextBocc> esTextsBocc = esParutionBocc.getTexts();
    assertFalse("La liste esTextsBocc générée est vide.", esTextsBocc.isEmpty());
    for (EsTextBocc esTextBocc : esTextsBocc) {
      assertTrue("Le texte cible ne contient pas de titre.", StringUtils.isNotBlank(esTextBocc.getTitle()));
      assertFalse("Le texte cible contient des caractères non désirés.", esTextBocc.getTitle().contains("?"));
      assertTrue("Le texte cible ne contient pas de PDF associé.", StringUtils.isNotBlank(esTextBocc.getFileName()));
      assertTrue("Le texte cible n'est ni rattaché au ministère du travail ou de l'agriculture.",
        TypeDepartmentBocc.AGR.getLabel().equals(esTextBocc.getDepartment())
        || TypeDepartmentBocc.TRA.getLabel().equals(esTextBocc.getDepartment()));
      if(!isNotForParution) {
        assertTrue("Le texte cible ne contient pas de date.", esTextBocc.getTexteDate() != null);
      }
    }
    // Verification que le nombre de documents parses & transformes correspondent a ce qui est attendu, i.e
    // present dans l'XML d'origine.
    assertEquals("Le nombre de documents emis par le ministere de l'agriculture ne correspond pas a celui attendu.",
        expectedNumberOfAgr, countDepartments(esTextsBocc, TypeDepartmentBocc.AGR.getLabel()));
    assertEquals("Le nombre de documents emis par le ministere du travail ne correspond pas a celui attendu.",
        expectedNumberOfTra, countDepartments(esTextsBocc, TypeDepartmentBocc.TRA.getLabel()));
  }

  /**
   * Methode permettant de compter le nombre d'emetteurs de different type dans les textes BOCC.
   *
   * @param esTextsBocc Liste de textes BOCC.
   * @param departmentLabel Libelle de l'emetteur du BOCC.
   * @return Le nombre d'emetteur specifique pour un ou plusieurs textes BOCC.
   */
  private int countDepartments(List<EsTextBocc> esTextsBocc, final String departmentLabel) {
    int count = 0;
    if(!esTextsBocc.isEmpty()) {
      for(EsTextBocc esTextBocc : esTextsBocc) {
        if(departmentLabel.equals(esTextBocc.getDepartment())){
          count ++;
        }
      }
    }
    return count;
  }

  /**
   * Methode permettant de verifier l'existence du fichier XML cible et d'en faire la serialisation.
   *
   * @param filePath Chemin du fichier XML cible.
   * @return Le fichier XML serialise (@link PARUTIONJOBOCC).
   * @throws IOException
   */
  private PARUTIONJOBOCC doSetUp(Path filePath) throws IOException {
    assertTrue("Le fichier XML cible n'existe pas.", filePath.toFile().exists());
    return this.reader.unmarshaller(FileUtils.readFileToString(filePath.toFile(), StandardCharsets.UTF_8));
  }

}
