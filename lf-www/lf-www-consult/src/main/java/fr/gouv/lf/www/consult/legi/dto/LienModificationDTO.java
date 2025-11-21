package fr.gouv.lf.www.consult.legi.dto;

public class LienModificationDTO {

  private String linkTitle;
  private String modifType;
  private String url;
  private String articleId;
  private String articleNum;

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public String getLinkTitle() {
      return linkTitle;
  }

  public void setLinkTitle(String linkTitle) {
      this.linkTitle = linkTitle;
  }

  public String getModifType() {
      return modifType;
  }

  public void setModifType(String modifType) {
      this.modifType = modifType;
  }

  public String getArticleId() {
    return articleId;
  }

  public void setArticleId(String articleId) {
    this.articleId = articleId;
  }

  public String getArticleNum() {
    return articleNum;
  }

  public void setArticleNum(String articleNum) {
    this.articleNum = articleNum;
  }


}
