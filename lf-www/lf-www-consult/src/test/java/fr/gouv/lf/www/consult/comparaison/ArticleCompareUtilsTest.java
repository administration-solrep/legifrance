package fr.gouv.lf.www.consult.comparaison;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class ArticleCompareUtilsTest {

  /**
   * Test de la méthode tokenizeContenuEtChargeLinearisationContenu avec contenu sans HTML comparer
   * avec contenu identique avec des balises HTML.
   */
  @Test
  public void testTokenizeContenuEtChargeLinearisationContenu1() {
    List<Paragraphe> paragraphes = ArticleCompareUtils.compareArticles(getArticleWithoutHtml(), getArticleWithHtml());
    Assert.assertEquals(1, paragraphes.size());
    Assert.assertEquals(EvolutionParagraphe.EGALITE, paragraphes.get(0).getEvolutionParagraphe());
  }

  /**
   * Test de la méthode tokenizeContenuEtChargeLinearisationContenu sur écart de texte.
   */
  @Test
  public void testTokenizeContenuEtChargeLinearisationContenu2() {
    List<Paragraphe> paragraphes = ArticleCompareUtils.compareArticles(getArticleHtmlTestCaseModif1(), getArticleHtmlTestCaseModif2());
    Assert.assertEquals(1, paragraphes.size());
    Assert.assertEquals(EvolutionParagraphe.MODIFICATION, paragraphes.get(0).getEvolutionParagraphe());
  }

  /**
   * Test de la méthode tokenizeContenuEtChargeLinearisationContenu sur la détection d'ajout de paragraphe.
   */
  @Test
  public void testTokenizeContenuEtChargeLinearisationContenuAjoutParagraphe() {
    List<Paragraphe> paragraphes = ArticleCompareUtils.compareArticles(getArticleHtmlSingleParagraphe(), getArticleHtmlTwoParagraphe());
    Assert.assertEquals(2, paragraphes.size());
    Assert.assertEquals(EvolutionParagraphe.AJOUT, paragraphes.get(1).getEvolutionParagraphe());
  }

  /**
   * Test de la méthode tokenizeContenuEtChargeLinearisationContenu sur la détection de suppression de paragraphe.
   */
  @Test
  public void testTokenizeContenuEtChargeLinearisationContenuSuppressionParagraphe() {
    List<Paragraphe> paragraphes = ArticleCompareUtils.compareArticles(getArticleHtmlTwoParagraphe(), getArticleHtmlSingleParagraphe());
    Assert.assertEquals(2, paragraphes.size());
    Assert.assertEquals(EvolutionParagraphe.SUPPRESSION, paragraphes.get(1).getEvolutionParagraphe());
  }

  /**
   * Test de la méthode tokenizeContenuEtChargeLinearisationContenu sur la modification de texte dans un tableau.
   */
  @Test
  public void testTokenizeContenuEtChargeLinearisationContenuOnTable() {
    List<Paragraphe> paragraphes = ArticleCompareUtils.compareArticles(getArticleHtmlWithTable1(), getArticleHtmlWithTable2());
    Assert.assertEquals(1, paragraphes.size());
    Assert.assertEquals(EvolutionParagraphe.MODIFICATION, paragraphes.get(0).getEvolutionParagraphe());
  }

  /**
   * Test de la méthode tokenizeContenuEtChargeLinearisationContenu sur la modification de texte avec exposant.
   */
  @Test
  public void testTokenizeContenuEtChargeLinearisationContenuWithExposant() {
    List<Paragraphe> paragraphes = ArticleCompareUtils.compareArticles(getArticleHtmlWithoutExposant(), getArticleHtmlWithExposant());
    Assert.assertEquals(1, paragraphes.size());
    Assert.assertEquals(EvolutionParagraphe.EGALITE, paragraphes.get(0).getEvolutionParagraphe());
  }

  private String getArticleWithoutHtml() {
    return "L'autorité administrative peut, par arrêté motivé, prononcer à l'encontre de toute personne dont le maintien en activité constituerait un danger pour la santé et la sécurité physique ou morale des pratiquants l'interdiction d'exercer, à titre temporaire ou définitif, tout ou partie des fonctions mentionnées aux articles L. 212-1, L. 223-1 ou L. 322-7 ou d'intervenir auprès de mineurs au sein des établissements d'activités physiques et sportives mentionnés à l'article L. 322-1.";
  }

  private String getArticleWithHtml() {
    return "<p>L'autorité administrative peut, par arrêté motivé, prononcer à l'encontre de toute personne dont le maintien en activité constituerait un danger pour la santé et la sécurité physique ou morale des pratiquants l'interdiction d'exercer, à titre temporaire ou définitif, tout ou partie des fonctions mentionnées aux articles <a href=\"/affichCodeArticle.do?cidTexte=LEGITEXT000006071318&idArticle=LEGIARTI000006547567&dateTexte=&categorieLien=cid\" title=\"Code du sport. - art. L212-1 (V)\">L. 212-1</a>, <a href=\"/affichCodeArticle.do?cidTexte=LEGITEXT000006071318&idArticle=LEGIARTI000006547607&dateTexte=&categorieLien=cid\" title=\"Code du sport. - art. L223-1 (V)\">L. 223-1 </a>ou <a href=\"/affichCodeArticle.do?cidTexte=LEGITEXT000006071318&idArticle=LEGIARTI000006547702&dateTexte=&categorieLien=cid\" title=\"Code du sport. - art. L322-7 (V)\">L. 322-7 </a>ou d'intervenir auprès de mineurs au sein des établissements d'activités physiques et sportives mentionnés à l'article <a href=\"/affichCodeArticle.do?cidTexte=LEGITEXT000006071318&idArticle=LEGIARTI000006547695&dateTexte=&categorieLien=cid\" title=\"Code du sport. - art. L322-1 (V)\">L. 322-1</a>. </p>";
  }

  private String getArticleHtmlTestCaseModif1() {
    return "<p>Toutefois, en cas d'urgence, l'autorité administrative peut, sans consultation de la commission, prononcer une interdiction temporaire d'exercice limitée à six mois.</p>";
  }

  private String getArticleHtmlTestCaseModif2() {
    return "<p>Toutefois, en cas d'urgence, l'autorité administrative peut, sans consultation de la commission, prononcer une interdiction temporaire d'exercice limitée à six mois. Dans le cas où l'intéressé fait l'objet de poursuites pénales, la mesure d'interdiction temporaire d'exercer auprès de mineurs s'applique jusqu'à l'intervention d'une décision définitive rendue par la juridiction compétente. </p>";
  }

  private String getArticleHtmlSingleParagraphe() {
    return "<p>Ceci est le premier paragraphe</p>";
  }

  private String getArticleHtmlTwoParagraphe() {
    return "<p>Ceci est le premier paragraphe</p><p>Ceci est le deuxième paragraphe</p>";
  }

  private String getArticleHtmlWithTable1() {
    return "<center><table border=\\\"1\\\"><tbody><tr><th>Radionucléides naturels</th><th>Valeur limite d'exemption<br/>\\n\\t\\t\\ten concentration (kBq/ kg)</th></tr><tr><td align=\\\"left\\\">K-40</td><td align=\\\"center\\\">10</td></tr><tr><td align=\\\"left\\\">U-238</td><td align=\\\"center\\\">1</td></tr><tr><td align=\\\"left\\\">Th-232</td><td align=\\\"center\\\">1</td></tr></tbody></table>";
  }

  private String getArticleHtmlWithTable2() {
    return "<center><table border=\\\"1\\\"><tbody><tr><th>Radionucléides</th><th>Valeur limite d'exemption<br/>\\n\\t\\t\\ten concentration (kBq/ kg)</th></tr><tr><td align=\\\"left\\\">K-40</td><td align=\\\"center\\\">10</td></tr><tr><td align=\\\"left\\\">U-238</td><td align=\\\"center\\\">1</td></tr><tr><td align=\\\"left\\\">Th-232</td><td align=\\\"center\\\">1</td></tr></tbody></table>";
  }

  private String getArticleHtmlWithExposant() {
    return "<p>Texte with 1.10<sup>9</sup></p>";
  }

  private String getArticleHtmlWithoutExposant() {
    return "<p>Texte with 1.109</p>";
  }
}
