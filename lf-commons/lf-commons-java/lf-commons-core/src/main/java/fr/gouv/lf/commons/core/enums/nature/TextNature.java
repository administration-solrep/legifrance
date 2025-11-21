package fr.gouv.lf.commons.core.enums.nature;

public enum TextNature {

  LODA("/loda/id/", "", "/loda/id/","/loda/article_lc/"),
  JORF("/jorf/id/", "", "/jorf/id/",""),
  CODE("/codes/texte_lc/", "/codes/section_lc/", "/codes/id/","/codes/article_lc/"),
  KALI("/conv_coll/id/", "/conv_coll/id/", "/conv_coll/id/","/conv_coll/article/"),
  JORFCONT("/jorf/jo/id/", "/jorf/jo/id/", "/jorf/jo/id/","");

  private final String url;

  private final String urlSection;

  private final String urlConsultById;

  private final String urlArticle;

  private TextNature(String url, String urlSection, String urlConsultById, String urlArticle) {
      this.url = url;
      this.urlSection = urlSection;
      this.urlConsultById = urlConsultById;
      this.urlArticle = urlArticle;
  }

  public String getUrl() {
      return url;
  }

  public String getUrlSection() {
      return urlSection;
  }

  public String getUrlConsultById() {
      return urlConsultById;
  }

  public String getUrlArticle() {
        return urlArticle;
    }
}
