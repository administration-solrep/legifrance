package fr.gouv.lf.pipeline.injector.core.reader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.apache.commons.lang.StringUtils;
import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienSectionXml;

/**
 * Classe de tests pour {@link SectionReader}.
 *
 * @author Sopra-Steria.
 *
 */
public class SectionReaderTest {

  private SectionReader sectionReader;
  private static final String BASE_1 = "src/test/resources/image_stock/platform/data/files/XML/section_ta/LEGI/SCTA";


  private static final String PATH_FILE_1 = BASE_1 + File.separator + "00/00/06/08/28/LEGISCTA000006082889.xml";
  private static final String DATE_FORMAT = "YYYY-MM-dd";

  @Before
  public void setUp() {
    this.sectionReader = new SectionReader();
    assertTrue("Le fichier XML cible n'existe pas.", new File(PATH_FILE_1).exists());

  }

  @Test
  public void testManageCharacters_WithPATH_FILE_1() {
    SectionXml section = this.sectionReader.process(PATH_FILE_1);

    // Le resultat du mapping avec le fichier XML ne doit pas etre nul.
    assertNotNull("La section générée est nulle.", section);
    assertEquals("LEGISCTA000006082889", section.getCid());

    assertEquals("Le présent chapitre ne comporte pas de dispositions réglementaires.", section.getCommentaire());

    assertEquals("1981-05-15", LegifranceDateUtils.formatDate(section.getDateDebut(), DATE_FORMAT));
    assertEquals("2010-07-01", LegifranceDateUtils.formatDate(section.getDateFin(), DATE_FORMAT));

    assertEquals("Annexes", section.getTitre());

    assertTrue(!section.getLiensSection().isEmpty());
    assertTrue(section.getLiensSection().size() == 1);
    StructureLienSectionXml lienSection = section.getLiensSection().get(0);
    assertEquals("LEGISCTA000006113262", lienSection.getId());
    assertEquals("LEGISCTA000006113262", lienSection.getCid());
    assertEquals("1981-05-15", LegifranceDateUtils.formatDate(lienSection.getDateDebut(), DATE_FORMAT));
    assertEquals("2010-07-01", LegifranceDateUtils.formatDate(lienSection.getDateFin(), DATE_FORMAT));
    assertEquals("ABROGE", lienSection.getEtat());
    assertEquals(Long.valueOf("42949"), lienSection.getOrdre());

    assertEquals("/LEGI/SCTA/00/00/06/11/32/LEGISCTA000006113262.xml", lienSection.getUrl());
    assertTrue(StringUtils.isNotEmpty((lienSection.getTitre())));
    assertTrue(section.getVersionPrecedente()==null);
    assertNotNull("La nota de la section est nulle.", section.getNota());
    assertNotNull("La notaHtml de la section est nulle.", section.getNotaHtml());

  }




}
