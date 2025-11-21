package fr.gouv.lf.pipeline.injector.core.reader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.conteneur.TmXml;
import fr.gouv.lf.pipeline.injector.model.kali.KaliContXml;

/**
 * Classe de tests pour {@link KaliContReader}.
 *
 * @author Sopra-Steria.
 *
 */
public class KaliContReaderTest {

  private KaliContReader kaliContReader;
  private static final String KALI_ROOT_ELEMENT = "IDCC";
  private static final String BASE_1 = "src/test/resources/image_stock/platform/data/files/XML/conteneur/KALI/CONT";


  private static final String PATH_FILE_1 = BASE_1 + File.separator + "00/00/05/63/50/KALICONT000005635082.xml";
  private static final String DATE_FORMAT = "YYYY-MM-dd";

  @Before
  public void setUp() {
    this.kaliContReader = new KaliContReader(KALI_ROOT_ELEMENT);
    assertTrue("Le fichier XML cible n'existe pas.", new File(PATH_FILE_1).exists());
  }

  @Test
  public void testManageStartElement_WithPATH_FILE_1() {
    KaliContXml kaliCont = this.kaliContReader.process(PATH_FILE_1);

    // Le resultat du mapping avec le fichier XML ne doit pas etre nul.
    assertNotNull("La section générée est nulle.", kaliCont);
    assertEquals("KALICONT000005635082", kaliCont.getId());
    assertEquals("PERIME", kaliCont.getEtat());
    assertEquals("KALI", kaliCont.getOrigine());
    assertEquals("Accord du 30 juin 2000 relatif à la cessation anticipée d'activité des salariés postés en fin de carrière", kaliCont.getTitre());
    assertEquals("2000-09-01", LegifranceDateUtils.formatDate(kaliCont.getDatePubli(), DATE_FORMAT));
    kaliCont.getStructureTxt().getTms().forEach(tm -> {
      assertEquals(0, countEmptyLienTxt(tm));
    });
  }

  private long countEmptyLienTxt(TmXml tmXml) {
    return tmXml.getLiensTxt().stream().filter(lien -> lien.getTitre().isEmpty()).count();
  }
}
