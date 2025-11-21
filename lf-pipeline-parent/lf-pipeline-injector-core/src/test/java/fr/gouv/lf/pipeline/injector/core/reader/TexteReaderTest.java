package fr.gouv.lf.pipeline.injector.core.reader;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link TexteReader}.
 *
 * @author Sopra-Steria.
 *
 */
public class TexteReaderTest {

  private static final String DATE_FORMAT = "yyyy-MM-dd";
  private static final String BASE = "src/test/resources/image_stock/platform/data/files/XML";
  private static final String XML_PATH1 = "texte/cnil/CNIL/TEXT/00/00/37/59/46/CNILTEXT000037594601.xml";
  private static final String XML_PATH2 = "texte/juri/admin/CETA/TEXT/00/00/29/92/66/CETATEXT000029926626.xml";
  private static final String XML_PATH3 = "texte/version/KALI/TEXT/00/00/05/63/97/KALITEXT000005639794.xml";
  private static final String XML_PATH4 = "texte/version/LEGI/TEXT/00/00/31/70/62/LEGITEXT000031706219.xml";
  private static final String XML_PATH5 = "texte/version/JORF/TEXT/00/00/36/97/09/JORFTEXT000036970924.xml";
  private static final String XML_JUFI = "texte/jufi/JUFI/TEXT/00/00/28/26/61/JUFITEXT000028266187.xml";
  private static final String XML_JUFI_CITATION_JP_HTML_CONTENT = "texte/jufi/JUFI/TEXT/00/00/41/67/24/JUFITEXT000041672469.xml";
  private static final String XML_KALI = "texte/version/KALI/TEXT/00/00/32/07/39/KALITEXT000032073944.xml";

  private static final String FULL_PATH_1 = BASE + File.separator + XML_PATH1;
  private static final String FULL_PATH_2 = BASE + File.separator + XML_PATH2;
  private static final String FULL_PATH_3 = BASE + File.separator + XML_PATH3;
  private static final String FULL_PATH_4 = BASE + File.separator + XML_PATH4;
  private static final String FULL_PATH_5 = BASE + File.separator + XML_PATH5;
  private static final String FULL_XML_JUFI = BASE + File.separator + XML_JUFI;
  private static final String FULL_XML_KALI = BASE + File.separator + XML_KALI;
  private static final String FULL_XML_CITATION_JP_HTML_CONTENT = BASE + File.separator + XML_JUFI_CITATION_JP_HTML_CONTENT;

  @Before
  public void setUp() {
    assertTrue("Le fichier 1 n'existe pas.", new File(FULL_PATH_1).exists());
    assertTrue("Le fichier 2 n'existe pas.", new File(FULL_PATH_2).exists());
    assertTrue("Le fichier 3 n'existe pas.", new File(FULL_PATH_3).exists());
    assertTrue("Le fichier 4 n'existe pas.", new File(FULL_PATH_4).exists());
    assertTrue("Le fichier 5 n'existe pas.", new File(FULL_PATH_5).exists());
    assertTrue("Le fichier XML JUFI n'existe pas.", new File(FULL_XML_JUFI).exists());
    assertTrue("Le fichier XML KALI n'existe pas.", new File(FULL_XML_KALI).exists());
  }

  @Test
  public void testManageCharacters_File1() {
    // Bloc META/META_COMMUN
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process(FULL_PATH_1);
    assertNotNull("Le texte généré est nul.", text);
    assertEquals("CNILTEXT000037594601", text.getId());
    assertEquals("CNIL", text.getOrigine());
    assertEquals("DELIBERATION", text.getNature());

    // Bloc META/META_SPEC
    assertEquals("Délibération 2018-343 du 8 novembre 2018", text.getTitre());
    assertEquals(
        "Délibération du bureau de la Commission nationale de l’informatique et des libertés\n"
            + "n° 2018-343 du 8 novembre 2018 décidant de rendre publique la mise en demeure\n"
            + "n°MED-2018-042 du 30 octobre 2018 prise à l’encontre de la société  VECTAURY\n",
        text.getTitreLong());
    assertEquals("2018-343", text.getNum());
    assertNull("NOR n'est pas nul.", text.getNor());
    assertNull("NATURE_DELIB n'est pas nul.", text.getNatureDelib());
    assertEquals("2018-11-08", LegifranceDateUtils.formatDate(text.getDateTexte(), DATE_FORMAT));
    assertNull("ORIGINE_PUBLI n'est pas nul.", text.getOriginePubli());
    assertNull("NUM_SEQUENCE n'est pas nul.", text.getNumsequence());
    assertEquals("2018-11-09", LegifranceDateUtils.formatDate(text.getDatePubli(), DATE_FORMAT));
    assertEquals("VIGUEUR", text.getEtat());

    // Bloc BLOC_TEXTUEL
    assertNotNull("Texte est nul.", text.getTexte());
    assertNotNull("TexteHTML est nul.", text.getTexteHtml());
  }

  @Test
  public void testManageCharacters_File2() {
    // Bloc META/META_COMMUN
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process(FULL_PATH_2);
    assertNotNull("Le texte généré est nul.", text);
    assertEquals("CETATEXT000029926626", text.getId());
    assertEquals("CETAT", text.getOrigine());
    assertEquals("Texte", text.getNature());

    // Bloc META/META_SPEC
    assertEquals("Conseil d'État, 7ème / 2ème SSR, 19/12/2014, 376642", text.getTitre());
    assertEquals("2014-12-19", LegifranceDateUtils.formatDate(text.getDateTexte(), DATE_FORMAT));
    assertEquals("Conseil d'État", text.getJuridiction());
    assertEquals("376642", text.getNum());
    assertEquals("2014-12-30", LegifranceDateUtils.formatDate(text.getDateVersement(), DATE_FORMAT));
    assertEquals("7ème / 2ème SSR", text.getFormation());
    assertEquals("B", text.getPublicationRecueil());
    assertNull("PRESIDENT n'est pas nul.", text.getPresident());
    assertEquals("SCP BORE, SALVE DE BRUNETON", text.getAvocats());
    assertEquals("M. Arno Klarsfeld", text.getRapporteur());
    assertEquals("M. Bertrand Dacosta", text.getCommissaire());
    assertEquals("ECLI:FR:CESSR:2014:376642.20141219", text.getEcli());

    // Bloc Texte
    assertNotNull("Sommaire est nul.", text.getSommaire());
    assertNotNull("Texte est nul.", text.getEcli());
    assertNotNull("TexteHTML est nul.", text.getTexteHtml());

  }

  @Test
  public void testManageCharacters_File3() {
    // Bloc META/META_COMMUN
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process(FULL_PATH_3);
    assertNotNull("Le texte généré est nul.", text);
    assertEquals("KALITEXT000005639794", text.getId());
    assertEquals("KALI", text.getOrigine());
    assertEquals("PROTOCOLE D'ACCORD", text.getNature());

    // META/META_SPEC
    assertEquals("KALITEXT000005639794", text.getCid());
    assertNull("NUM n'est pas nul.", text.getNum());
    assertNull("NUM_PARUTION n'est pas nul.", text.getNumParution());
    assertNull("NUM_SEQUENCE n'est pas nul.", text.getNumsequence());
    assertEquals("ASET9850478M", text.getNor());
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(text.getDatePubli(), DATE_FORMAT));
    assertEquals("1998-08-18", LegifranceDateUtils.formatDate(text.getDateTexte(), DATE_FORMAT));
    assertEquals("2008-01-31", LegifranceDateUtils.formatDate(text.getDateDerniereModif(), DATE_FORMAT));
    assertNull("ORIGINE_PUBLI n'est pas nul.", text.getOriginePubli());
    assertEquals("Textes Attachés", text.getTypeTexte().getValue());
    assertNotNull("CONTENEURS_STRUCTURE est nul", text.getConteneurs());

  }

  @Test
  public void testManageCharacters_File4() {
    // Bloc META/META_COMMUN
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process(FULL_PATH_4);
    assertNotNull("Le texte généré est nul.", text);
    assertEquals("LEGITEXT000031706219", text.getId());
    assertEquals("LEGI", text.getOrigine());
    assertEquals("LOI", text.getNature());

    // Bloc META/META_SPEC/META_TEXTE_CHRONICLE
    assertNotNull("CID est nul.", text.getCid());
    assertEquals("JORFTEXT000031701525", text.getCid());
    assertEquals("2015-1779", text.getNum());
    assertEquals("0301", text.getNumParution());
    assertEquals("4", text.getNumsequence());
    assertEquals("PRMX1515110L", text.getNor());
    assertEquals("2015-12-29", LegifranceDateUtils.formatDate(text.getDatePubli(), DATE_FORMAT));
    assertEquals("2015-12-28", LegifranceDateUtils.formatDate(text.getDateTexte(), DATE_FORMAT));
    assertEquals("2016-03-19", LegifranceDateUtils.formatDate(text.getDateDerniereModif(), DATE_FORMAT));
    assertEquals("JORF n°0301 du 29 décembre 2015", text.getOriginePubli());

    // Bloc META/META_SPEC/META_TEXTE_VERSION
    assertEquals("1.0", text.getVersion());
    assertEquals("LOI n°2015-1779 du 28 décembre 2015", text.getTitre());
    assertEquals("LOI n° 2015-1779 du 28 décembre 2015 relative à la gratuité et aux modalités de la "
        + "réutilisation des informations du secteur public (1)", text.getTitreLong());
    assertEquals("1.0", text.getVersion());
    assertEquals("VIGUEUR", text.getEtat());
    assertEquals("2015-12-30", LegifranceDateUtils.formatDate(text.getDateDebut(), DATE_FORMAT));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(text.getDateFin(), DATE_FORMAT));
    assertNull("AUTORITE n'est pas nul.", text.getAutorite());
    assertNull("MINISTERE n'est pas nul.", text.getMinistere());
    assertTrue("LIENS n'est pas vide.", text.getLiens().isEmpty());
    assertEquals("[JORFDOLE000030963991]", text.getDossiersLegislatifsIds().toString());
    assertEquals("JORFTEXT000031701525", text.getVersionPrecedente());

    assertNotNull("VISAS est nul.", text.getVisasHtml());
    assertNotNull("signatairesHtml est nul.", text.getSignatairesHtml());
    assertNotNull("TP est nul.", text.getTravauxPreparatoiresHtml());
    assertTrue("NOTA n'est pas vide.", text.getNota().isEmpty());
    assertTrue("SM n'est pas vide.", text.getResumeHtml().isEmpty());

  }

  @Test
  public void testManageCharacters_File5() {
    // Bloc META/META_COMMUN
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process(FULL_PATH_5);
    assertNotNull("Le texte généré est nul.", text);
    assertEquals("JORFTEXT000036970924", text.getId());
    assertEquals("JORF", text.getOrigine());
    assertEquals("INFORMATIONS_PARLEMENTAIRES", text.getNature());

    // Bloc META/META_SPEC
    assertEquals("JORFTEXT000036970924", text.getCid());
    assertEquals("0124", text.getNumParution());
    assertEquals("109", text.getNumsequence());
    assertEquals("INPX1801349X", text.getNor());
    assertEquals("2018-06-01", LegifranceDateUtils.formatDate(text.getDatePubli(), DATE_FORMAT));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(text.getDateTexte(), DATE_FORMAT));
    assertEquals("JORF n°0124 du 1 juin 2018", text.getOriginePubli());
    assertEquals("JORFCONT000036969963", text.getIdConteneur());
    assertEquals("INITIALE", text.getVersion());
    assertEquals("Informations parlementaires", text.getTitre());
    assertNotNull("TITREFULL est nul.", text.getTitreLong());
    assertEquals("Office parlementaire d'évaluation des choix scientifiques et technologiques",
        text.getTitreLong());
    assertEquals(false, text.getInap());
    assertEquals("14", text.getPagePdf());
  }

  @Test
  public void testManageCharacters_JufiFile() {
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process(FULL_XML_JUFI);
    assertNotNull("Le texte généré est nul.", text);
    assertTrue("Aucun sommaire pour ce texte JUFI.", MapUtils.isNotEmpty(text.getSommaire()));
    assertEquals(4, text.getSommaire().size());
    assertEquals("Lycée Jean Mermoz à Montpellier (Hérault) - Appel d'un jugement de la chambre régionale des comptes (CRC) de Languedoc-Roussillon", text.getDemandeur());
    assertTrue("Pas de citation JP extraite", StringUtils.isNotEmpty(text.getCitationJp()));
    assertTrue("Pas de citation JP HTML extraite", StringUtils.isNotEmpty(text.getCitationJpHtml()));

    TexteXml textXmlCitationJpHtml = reader.process(FULL_XML_CITATION_JP_HTML_CONTENT);
    assertNotNull("Le texte généré est nul.", textXmlCitationJpHtml);
    assertTrue("Aucun sommaire pour ce texte JUFI.", MapUtils.isNotEmpty(textXmlCitationJpHtml.getSommaire()));
    assertTrue("Pas de citation JP extraite", StringUtils.isNotEmpty(textXmlCitationJpHtml.getCitationJp()));
    assertTrue("Pas de citation JP HTML extraite", StringUtils.isNotEmpty(textXmlCitationJpHtml.getCitationJpHtml()));
    assertTrue("Pas de fermeture de balise italique", textXmlCitationJpHtml.getCitationJpHtml().contains("</i>"));
    assertEquals(9, textXmlCitationJpHtml.getSommaire().size());
    assertTrue("Pas de fermeture de balise paragraphe", textXmlCitationJpHtml.getSommaire().get("1").getAna().contains("</p>"));
  }

  @Test
  public void testManageCharacters_KaliFile() {
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process(FULL_XML_KALI);
    assertNotNull("Le texte généré est nul.", text);
    assertTrue("Le libellé d'extension est nul.", StringUtils.isNotEmpty(text.getLibelleExtension()));
    assertTrue("Le libellé d'élargissement est nul.", StringUtils.isNotEmpty(text.getLibelleElargissement()));
  }

  @Test(expected = TechnicalException.class)
  public void manageCharacters_InvalidFile() {
    TexteReader reader = new TexteReader();
    TexteXml text = reader.process("invalid/path/to/file.xml");
  }
}
