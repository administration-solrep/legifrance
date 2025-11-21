package fr.gouv.lf.pipeline.injector.core.reader.bocc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import fr.gouv.lf.pipeline.injector.core.generated.bocc.AGR;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.ANNONCEREF;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.ARRETESEXT;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.AVENANTSACCORDS;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.BROCHURE;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.BROCHURES;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.CONVAVENANTSACCORDS;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.DONNEES;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.GESTION;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.PARUTIONJOBOCC;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.TRA;



/**
 * Classe de tests pour {@link BoccReader}.
 *
 * @author Sopra-Steria.
 */
public class BoccReaderTest {

  private static final String PATH_XML_BOCC = "src/test/resources/bocc/CCO20170028.xml";
  private static final String PATH_XML_BOCC_BEFORE_2011 = "src/test/resources/bocc/CCO20050001.xml";
  private static final String PATH_XML_BOCC_WITH_UTF8_BOM = "src/test/resources/bocc/CCO20200005.xml";

  private BoccReader reader;
  private PARUTIONJOBOCC result;

  @Test
  public void testUnmarshaller_withPost2011Bocc() throws IOException {
    this.result =  doActions(PATH_XML_BOCC);
    assertNotNull("Le résultat généré est nul.", this.result);
    assertEquals("20170028", this.result.getNumparution());
    assertEquals("29072017", this.result.getDateparution());
    checkOnMarshalledContent(Boolean.TRUE, Boolean.TRUE);
  }

  @Test
  public void testUnmarshaller_withAnte2011Bocc() throws IOException {
    this.result =  doActions(PATH_XML_BOCC_BEFORE_2011);
    assertNotNull("Le résultat généré est nul.", this.result);
    assertEquals("20050001", this.result.getNumparution());
    assertEquals("05022005", this.result.getDateparution());
    checkOnMarshalledContent(Boolean.TRUE, Boolean.TRUE);
  }

  @Test
  public void testUnmarshaller_withUtf8WithBom() throws IOException {
    this.result =  doActions(PATH_XML_BOCC_WITH_UTF8_BOM);
    assertNotNull("Le résultat généré est nul.", this.result);
    assertEquals("20200005", this.result.getNumparution());
    assertEquals("15022020", this.result.getDateparution());
    checkOnMarshalledContent(Boolean.TRUE, Boolean.TRUE);
  }

  private void checkOnMarshalledContent(boolean isTra, boolean isAgr) {
    if(isAgr) {
      AGR agr = this.result.getAGR();
      assertNotNull("Le bloc AGR n'est pas présent.", agr);
      CONVAVENANTSACCORDS ca = agr.getCONVAVENANTSACCORDS();
      assertNotNull("Le bloc CONVAVENANTSACCORDS n'est pas présent.", ca);
      assertTrue("Le bloc CONVAVENANTSACCORDS ne contient pas d'annonceref.", !ca.getANNONCEREF().isEmpty());
      checkOnAnnoncesRef(ca.getANNONCEREF());
      ARRETESEXT arretesExtAGR = agr.getARRETESEXT();
      if(arretesExtAGR != null) {
        checkOnAnnoncesRef(arretesExtAGR.getANNONCEREF());
      }
    }
    if(isTra) {
      TRA tra = this.result.getTRA();
      assertNotNull("Le bloc TRA n'est pas présent.", tra);
      ARRETESEXT arretesExtTRA = tra.getARRETESEXT();
      if(arretesExtTRA != null) {
        checkOnAnnoncesRef(arretesExtTRA.getANNONCEREF());
      }
      AVENANTSACCORDS avenantsAccords = tra.getAVENANTSACCORDS();
      assertNotNull(avenantsAccords);
      assertTrue("Le bloc AVENANTSACCORDS ne contient pas d'annonceref.", !avenantsAccords.getANNONCEREF().isEmpty());
      checkOnAnnoncesRef(avenantsAccords.getANNONCEREF());
    }
  }

  /**
   * Methode permettant de faire les verifications sur une liste d'objets {@link ANNONCESREF}.
   *
   * @param annoncesRefs Annonces des BOCC.
   */
  private void checkOnAnnoncesRef(List<ANNONCEREF> annoncesRefs) {
    for(ANNONCEREF annonceRef : annoncesRefs) {
      GESTION gestion = annonceRef.getGESTION();
      assertNotNull("Le bloc GESTION est nul.", gestion);
      assertTrue("Le bloc GESTION ne contient pas de NOJO.", isValid(gestion.getNOJO().getContent()));
      assertTrue("Le bloc GESTION ne contient pas de NUM_ANN.", isValid(gestion.getNUMANN().getContent()));
      assertTrue("Le bloc GESTION ne contient pas de NOM_HTML.",isValid(gestion.getNOMHTML().getContent()));
      assertTrue("Le bloc GESTION ne contient pas de ENTETE_TITRE.", isValid(gestion.getENTETETITRE().getContent()));
      assertTrue("Le bloc GESTION ne contient pas de TEXTE_NATURE.", isValid(gestion.getTEXTENATURE().getContent()));
      assertTrue("Le bloc GESTION ne contient pas de TEXTE_DATE.", isValid(gestion.getTEXTEDATE().getContent()));
      assertTrue("Le bloc GESTION ne contient pas de TEXTE_TITRE.", isValid(gestion.getTEXTETITRE().getContent()));
      assertTrue("Le bloc GESTION ne contient pas de NOR.", isValid(gestion.getNOR().getContent()));
      assertTrue("Le bloc CONVAVENANTSACCORDS ne contient pas de données.", !annonceRef.getDONNEES().isEmpty());
      for(DONNEES donnees : annonceRef.getDONNEES()) {
        BROCHURES brochures = donnees.getBROCHURES();
        assertNotNull("Les DONNEES ne contiennent pas de BROCHURES.", brochures);
        for(BROCHURE brochure : brochures.getBROCHURE()) {
          List<Object> partsOfBrochure = brochure.getNUMBROCOrENTETEBROCOrAUTRES();
          for(int i = 0; i < partsOfBrochure.size(); i++) {
            assertNotNull(partsOfBrochure.get(i));
          }
        }
      }
    }
  }

  /**
   * Methode permettant de faire des actions avant lancement des tests (i.e serialisation du fichier XML).
   *
   * @param filePath Chemin du fichier XML cible.
   * @throws IOException
   */
  private PARUTIONJOBOCC doActions(String filePath) throws IOException {
    this.reader = new BoccReader();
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
