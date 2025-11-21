/**
 *
 */
package fr.gouv.lf.pipeline.injector.model;

import java.util.Date;

/**
 *
 */
public class LienXml {
  private String textCid;
  private String textTitle;
  private String linkType;
  private String linkOrientation;
  private String articleNum;
  private String articleId;
  private String natureText;
  private Date datePubliTexte;
  private Date dateSignaTexte;
  private Date dateDebutCible;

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

  public String getLinkType() {
      return linkType;
  }

  public void setLinkType(String linkType) {
      this.linkType = linkType;
  }

  public String getLinkOrientation() {
      return linkOrientation;
  }

  public void setLinkOrientation(String linkOrientation) {
      this.linkOrientation = linkOrientation;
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

  public String getNatureText() {
      return natureText;
  }

  public void setNatureText(String natureText) {
      this.natureText = natureText;
  }

  public Date getDatePubliTexte() {
      return datePubliTexte;
  }

  public void setDatePubliTexte(Date datePubliTexte) {
      this.datePubliTexte = datePubliTexte;
  }

  public Date getDateSignaTexte() {
      return dateSignaTexte;
  }

  public void setDateSignaTexte(Date dateSignaTexte) {
      this.dateSignaTexte = dateSignaTexte;
  }

  public Date getDateDebutCible() {
      return dateDebutCible;
  }

  public void setDateDebutCible(Date dateDebutCible) {
      this.dateDebutCible = dateDebutCible;
  }

}
