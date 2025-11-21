package fr.gouv.lf.pipeline.injector.model.article;

public class ArticleVersionXml {

  private String etat;
  private ArticleVersionLienArticleXml liensArticle;

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public ArticleVersionLienArticleXml getLiensArticle() {
      return liensArticle;
  }

  public void setLiensArticle(ArticleVersionLienArticleXml liensArticle) {
      this.liensArticle = liensArticle;
  }

}
