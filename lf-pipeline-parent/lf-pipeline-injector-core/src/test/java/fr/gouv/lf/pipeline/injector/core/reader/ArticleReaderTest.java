package fr.gouv.lf.pipeline.injector.core.reader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleConteneurXml;

/**
 * Classe de tests pour {@link ArticleReader}.
 *
 * @author Sopra-Steria.
 *
 */
public class ArticleReaderTest {

  private ArticleReader articleReader;
  private static final String BASE_1 = "src/test/resources/image_stock/platform/data/files/XML/article/JORF/ARTI";
  private static final String BASE_2 = "src/test/resources/image_stock/platform/data/files/XML/article/KALI/ARTI";
  private static final String PATH_FILE_1 = BASE_1 + File.separator + "00/00/29/21/83/JORFARTI000029218302.xml";
  private static final String PATH_FILE_2 = BASE_1 + File.separator + "00/00/00/96/14/JORFARTI000000961436.xml";
  private static final String PATH_FILE_3 = BASE_2 + File.separator + "00/00/05/76/57/KALIARTI000005765715.xml";
  private static final String PATH_FILE_WITH_LONG_ACT_PRO = BASE_2 + File.separator + "00/00/05/76/57/KALIARTI000019747222.xml";
  private static final String DATE_FORMAT = "YYYY-MM-dd";
  private static final String PATH_KALIARTI_WITH_LONG_ACT_PRO = BASE_2 + File.separator + "00/00/19/74/72/KALIARTI000019747222.xml";

  @Before
  public void setUp() {
    this.articleReader = new ArticleReader();
    assertTrue("Le fichier XML cible n'existe pas.", new File(PATH_FILE_1).exists());
    assertTrue("Le fichier XML cible n'existe pas.", new File(PATH_FILE_2).exists());
    assertTrue("Le fichier XML cible n'existe pas.", new File(PATH_FILE_3).exists());
    assertTrue("Le fichier "+ PATH_FILE_WITH_LONG_ACT_PRO +" n'existe pas.", new File(PATH_FILE_WITH_LONG_ACT_PRO).exists());
  }

  @Test
  public void testManageCharacters_WithPATH_FILE_1() {
    ArticleXml article = this.articleReader.process(PATH_FILE_1);

    // Le resultat du mapping avec le fichier XML ne doit pas etre nul.
    assertNotNull("L'article généré est nul.", article);

    // Vérification du mapping du bloc "META_COMMUN".
    assertEquals("JORFARTI000029218302", article.getId());
    assertEquals("/eli/ordonnance/2014/7/10/DEFX1411031R/jo/article_1", article.getIdEli());
    assertEquals("JORF", article.getOrigine());
    assertEquals("Article", article.getNature());
    assertEquals("/eli/ordonnance/2014/7/10/2014-792/jo/article_1", article.getIdEliAlias());

    // Vérification du mapping du bloc "META_SPEC".
    assertTrue(StringUtils.isEmpty(article.getCid()));
    assertTrue(StringUtils.isEmpty(article.getVersionPrecedente()));
    assertEquals("1", article.getNum());
    assertEquals("INITIALE", article.getVersionArticle());
    assertTrue(StringUtils.isEmpty(article.getEtat()));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(article.getDateDebut(), DATE_FORMAT));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(article.getDateFin(), DATE_FORMAT));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(article.getDateDebutExtension(), DATE_FORMAT));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(article.getDateFinExtension(), DATE_FORMAT));
    assertEquals("ENTIEREMENT_MODIF", article.getType());
    assertEquals("0", article.getInap());
    assertEquals(Long.valueOf(524287), article.getOrdre());
    assertTrue(CollectionUtils.isEmpty(article.getCalipsos()));
    assertTrue(StringUtils.isEmpty(article.getSurtitre()));
    assertTrue(StringUtils.isEmpty(article.getHistorique()));

    // Vérification du mapping du bloc "BLOC_TEXTUEL".
    assertTrue(StringUtils.isNotEmpty(article.getTexte()));
    assertTrue(StringUtils.isNotEmpty(article.getTexteHtml()));

    // Vérification du mapping des blocs "TM".
    assertEquals("Titre IER : DISPOSITIONS RELATIVES AUX COMMISSAIRES DES ARMÉES", article.getSectionParentTitre());
    assertEquals("JORFSCTA000029218295", article.getSectionParentId());
    assertEquals("JORFSCTA000029218295", article.getSectionParentCid());
  }

  @Test
  public void testManageCharacters_WithPATH_FILE2() {
    ArticleXml article = this.articleReader.process(PATH_FILE_2);

    // Le resultat du mapping avec le fichier XML ne doit pas etre nul.
    assertNotNull("L'article généré est nul.", article);

    assertTrue(StringUtils.isEmpty(article.getCid()));
    assertTrue(StringUtils.isEmpty(article.getVersionPrecedente()));
    assertTrue(StringUtils.isEmpty(article.getEtat()));
    assertTrue(CollectionUtils.isEmpty(article.getCalipsos()));
    assertTrue(StringUtils.isEmpty(article.getSurtitre()));
    assertTrue(StringUtils.isEmpty(article.getHistorique()));

    // Vérification du mapping du bloc "BLOC_TEXTUEL".
    assertTrue(StringUtils.isNotEmpty(article.getTexte()));
    assertTrue(StringUtils.isNotEmpty(article.getTexteHtml()));
  }

  @Test
  public void testManageCharacters_WithPATH_FILE3() {
    ArticleXml article = this.articleReader.process(PATH_FILE_3);

    // Le resultat du mapping avec le fichier XML ne doit pas etre nul.
    assertNotNull("L'article généré est nul.", article);

    // Vérification du mapping du bloc "META_COMMUN".
    assertEquals("KALIARTI000005765715", article.getId());
    assertEquals("KALIARTI000005765715", article.getCid());
    assertEquals("KALI", article.getOrigine());
    assertEquals("Article", article.getNature());


    assertEquals("1.0", article.getVersionArticle());
    assertEquals("ABROGE", article.getEtat());
    assertEquals("Abrogé par Accord du 26 novembre 2004 art. 29 BO conventions collectives 2005-1.", article.getHistorique());
    assertEquals("2000-07-05", LegifranceDateUtils.formatDate(article.getDateDebut(), DATE_FORMAT));
    assertEquals("2004-11-26", LegifranceDateUtils.formatDate(article.getDateFin(), DATE_FORMAT));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(article.getDateDebutExtension(), DATE_FORMAT));
    assertEquals("2999-01-01", LegifranceDateUtils.formatDate(article.getDateFinExtension(), DATE_FORMAT));
    assertTrue(!article.getConteneurs().isEmpty());
    assertTrue(article.getConteneurs().size() == 1);
    ArticleConteneurXml articleConteneur = article.getConteneurs().get(0);
    assertNotNull("L'article conteneur est nul.", articleConteneur);
    assertEquals("IDCC", articleConteneur.getNature());
    assertEquals("0000000000002120", articleConteneur.getNumero());
    assertEquals("Convention collective nationale de la banque du 10 janvier 2000.  Etendue par arrêté du 17 novembre 2004 JORF 11 décembre 2004.", articleConteneur.getTitre());

    // Vérification du mapping du bloc "BLOC_TEXTUEL".
    assertTrue(StringUtils.isNotEmpty(article.getTexte()));
    assertTrue(StringUtils.isNotEmpty(article.getTexteHtml()));
  }

  @Test
  public void testKaliArtiWithLongActPro() {
    ArticleXml article = this.articleReader.process(PATH_KALIARTI_WITH_LONG_ACT_PRO);
    assertNotNull("L'article généré est nul.", article);
    int size = article.getActivitePro().size();
    assertTrue("La liste d'activités pro contiennent "+ size +" éléments", size == 1);
  }

}
