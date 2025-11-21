package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.article.Lien;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.pipeline.injector.core.reader.ArticleReader;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;

/**
 * Classe de tests pour {@link ArticleTransformer}.
 *
 * @author Sopra-Steria.
 */
public class ArticleTransformerTest {

  private static final String BASE_ARTICLE = "src/test/resources/image_stock/platform/data/files/XML/article";
  private static final String BASE_KALIARTI = "KALI/ARTI";
  private static final String BASE_LEGIARTI = "LEGI/ARTI";
  private static final String BASE_JORFARTI = "JORF/ARTI";
  private static final String PATH_JORFARTI = BASE_ARTICLE + File.separator + BASE_JORFARTI + File.separator + "00/00/00/96/14/JORFARTI000000961436.xml";
  private static final String PATH_LEGIARTI = BASE_ARTICLE + File.separator + BASE_LEGIARTI + File.separator + "00/00/06/19/97/LEGIARTI000006199729.xml";
  private static final String PATH_KALIARTI_WITH_RENVOI_TAG_ONLY = BASE_ARTICLE + File.separator + BASE_KALIARTI + File.separator + "00/00/38/41/80/KALIARTI000038418030.xml";
  private static final String PATH_KALIARTI_WITH_SIMPLE_RENVOI = BASE_ARTICLE + File.separator + BASE_KALIARTI + File.separator + "00/00/05/85/95/KALIARTI000005859596.xml";
  private static final String RENVOI_VALUE = "(1)";

  @Test
  public void testTransformForKaliArti_withRenvoiHtml() {
    Map<String, Boolean> params = getFileParameters(false, true, true, true, true, true, true);
    assertsOnTransformedArticle(buildEsArticle(PATH_KALIARTI_WITH_RENVOI_TAG_ONLY), Arrays.asList("4"), params, Fond.KALI);
  }

  @Test
  public void testTransformForKaliArti_withRenvoiSimple() {
    Map<String, Boolean> params = getFileParameters(true, true, true, false, true, true, true);
    assertsOnTransformedArticle(buildEsArticle(PATH_KALIARTI_WITH_SIMPLE_RENVOI), Arrays.asList("4"), params, Fond.KALI);
  }

  @Test
  public void testTransformForLegiArti() {
    Map<String, Boolean> params = getFileParameters(true, false, false, true, true, false, false);
    assertsOnTransformedArticle(buildEsArticle(PATH_LEGIARTI), Arrays.asList("33"), params, Fond.LEGI);
  }

  @Test
  public void testTransformForJorfArti() {
    Map<String, Boolean> params = getFileParameters(false, false, false, false, true, false, false);
    assertsOnTransformedArticle(buildEsArticle(PATH_JORFARTI), new ArrayList<>(), params, Fond.JORF);
  }

  /**
   * Methode permettant de verifier la bonne transformation sur les champs du
   * modele Article qui sera indexe dans ElasticSearch.
   *
   * @param transformedArticle Article transforme, quisera indexe dans ElasticSearch.
   * @param computedNums Numeros d'articles generes.
   * @param params Parametres propres au fichier cible.
   * @param fund Fond cible.
   */
  private void assertsOnTransformedArticle(Article transformedArticle, List<String> computedNums, Map<String, Boolean> params, Fond fund) {
    assertNotNull("L'article transformé est nul.", transformedArticle);
    assertTrue("Le KALIARTI transformé ne comporte pas d'état.", StringUtils.isNotEmpty(transformedArticle.getEtat()));
    assertTrue("Le KALIARTI transformé ne comporte pas de titres.", !transformedArticle.getTextTitles().isEmpty());
    if (params.get("hasActivitesPro")) {
      assertTrue("Le KALIARTI transformé ne comporte pas d'activitésPro.", !transformedArticle.getActivitePro().isEmpty());
    }
    if (params.get("hasNumeroBrochure")) {
      assertTrue("Le KALIARTI transformé ne comporte pas de numéro de brochure.", !transformedArticle.getNumeroBrochure().isEmpty());
    }
    if (params.get("hasConteneurs")) {
      assertsOnContainers(transformedArticle.getConteneurs());
    }
    if (params.get("hasLiensAutres")) {
      assertsOnLiensAutres(transformedArticle.getLienAutres());
    }
    if (params.get("hasLiensModifications")) {
      assertsOnLiensModification(transformedArticle.getLienModifications());
    }
    if(params.get("hasVersionsArticles")) {
      assertsOnArticleVersions(transformedArticle.getArticleVersions(), fund);
    }
    assertEquals(computedNums, transformedArticle.getComputedNums());
    if (params.get("hasRenvoi")) {
      assertEquals(RENVOI_VALUE, transformedArticle.getRenvoi());
    }
  }

  private void assertsOnArticleVersions(List<ArticleVersion> articleVersions, Fond fund) {
    assertTrue("Le KALIARTI transformé ne comporte pas de versions d'articles.", !articleVersions.isEmpty());
    for(ArticleVersion articleVersion : articleVersions) {
      assertTrue("La version d'article ne comporte pas d'id.", StringUtils.isNotEmpty(articleVersion.getId()));
      if(!Fond.JORF.equals(fund)) {
        assertTrue("La version d'article ne comporte pas d'état.", StringUtils.isNotEmpty(articleVersion.getEtat()));
        assertTrue("La version d'article ne comporte pas de version.", StringUtils.isNotEmpty(articleVersion.getVersion()));
      }
    }
  }

  private void assertsOnContainers(List<Conteneur> containers) {
    assertTrue("Le KALIARTI transformé ne comporte pas de conteneurs.", !containers.isEmpty());
    for (Conteneur container : containers) {
      assertTrue("Le conteneur ne comporte pas de CID", StringUtils.isNotEmpty(container.getCid()));
      assertTrue("Le conteneur ne comporte pas d'état", StringUtils.isNotEmpty(container.getEtat()));
      assertTrue("Le conteneur ne comporte pas de nature", StringUtils.isNotEmpty(container.getNature()));
      assertTrue("Le conteneur ne comporte pas de num", StringUtils.isNotEmpty(container.getNum()));
      assertTrue("Le conteneur ne comporte pas de numéro", StringUtils.isNotEmpty(container.getNumero()));
      assertTrue("Le conteneur ne comporte pas de titre", StringUtils.isNotEmpty(container.getTitre()));
      assertNotNull("Le conteneur ne comporte pas de date", container.getDatePubli());
    }
  }

  private void assertsOnLiensAutres(List<Lien> liensAutres) {
    assertTrue("Le KALIARTI transformé ne comporte pas de liens autres.", !liensAutres.isEmpty());
    for (Lien lienAutre : liensAutres) {
      assertTrue("Le lien de modification ne comporte pas de textCid", StringUtils.isNotEmpty(lienAutre.getTextCid()));
      assertTrue("Le lien de modification ne comporte pas de textTitle", StringUtils.isNotEmpty(lienAutre.getTextTitle()));
      assertTrue("Le lien de modification ne comporte pas de linkType", StringUtils.isNotEmpty(lienAutre.getLinkType()));
    }
  }

  private void assertsOnLiensModification(List<LienModification> liensModifications) {
    assertTrue("Le KALIARTI transformé ne comporte pas de liens de modifications.", !liensModifications.isEmpty());
    for (LienModification lienModification : liensModifications) {
      assertTrue("Le lien de modification ne comporte pas de textCid", StringUtils.isNotEmpty(lienModification.getTextCid()));
    }
  }

  private Article buildEsArticle(String filePath) {
    ArticleReader reader = new ArticleReader();
    ArticleXml xml = reader.process(filePath);
    assertNotNull("L'objet ArticleXml généré est nul.", xml);
    return ArticleTransformer.getInstance().transform(xml);
  }

  private Map<String, Boolean> getFileParameters(boolean hasLiensAutres, boolean hasActivitesPro,
      boolean hasNumeroBrochure, boolean hasLiensModifications, boolean hasVersionsArticles,
      boolean hasConteneurs, boolean hasRenvoi) {
    Map<String, Boolean> params = new HashMap<>();
    params.put("hasLiensAutres", hasLiensAutres);
    params.put("hasActivitesPro", hasActivitesPro);
    params.put("hasNumeroBrochure", hasNumeroBrochure);
    params.put("hasLiensModifications", hasLiensModifications);
    params.put("hasVersionsArticles", hasVersionsArticles);
    params.put("hasConteneurs", hasConteneurs);
    params.put("hasRenvoi", hasRenvoi);
    return params;
  }

}
