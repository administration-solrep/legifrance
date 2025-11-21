package fr.gouv.lf.commons.impl.model.article;

import io.swagger.v3.oas.annotations.media.Schema;

public class Lien {

  @Schema(example="JORFTEXT000030978561", description="Chronical ID du texte lié")
  private String textCid;

  @Schema(example="LOI n°2015-990 du 6 août 2015 - art. 53 (V)", description="Titre du texte lié")
  private String textTitle;

  @Schema(example="MODIFIE", description="Type de lien")
  private String linkType;

  @Schema(example="cible", description="Sens de la modification")
  private String linkOrientation;

  @Schema(example="53", description="Numéro de l'article lié")
  private String articleNum;

  @Schema(example="LEGIARTI000032930490", description="Identifiant de l'article lié")
  private String articleId;

  @Schema(example="LOI", description="Nature du texte lié")
  private String natureText;

  public Lien() {

  }

  public Lien(String textCid, String textTitle, String linkType, String linkOrientation,
        String articleNum, String articleId, String natureText) {
      super();
      this.textCid = textCid;
      this.textTitle = textTitle;
      this.linkType = linkType;
      this.linkOrientation = linkOrientation;
      this.articleNum = articleNum;
      this.articleId = articleId;
      this.natureText = natureText;
  }

  public String getLinkType() {
      return linkType;
  }

  public String getLinkOrientation() {
      return linkOrientation;
  }

  public String getNatureText() {
      return natureText;
  }

  public void setNatureText(String natureText) {
      this.natureText = natureText;
  }

  public void setLinkType(String linkType) {
      this.linkType = linkType;
  }

  public void setLinkOrientation(String linkOrientation) {
      this.linkOrientation = linkOrientation;
  }

  public String getTextCid() {
      return textCid;
  }

  public void setTextCid(String textCid) {
      this.textCid = textCid;
  }

  public String getTextTitle() {
      return textTitle;
  }

  public void setTextTitle(String textTitle) {
      this.textTitle = textTitle;
  }

  public String getArticleNum() {
      return articleNum;
  }

  public void setArticleNum(String articleNum) {
      this.articleNum = articleNum;
  }

  public String getArticleId() {
      return articleId;
  }

  public void setArticleId(String articleId) {
      this.articleId = articleId;
  }

}
