package fr.gouv.lf.pipeline.injector.model.texte;

public class TexteSommaireXml {

  private String sctPrincipal;
  private String sctReference;
  private String ana;

  public String getSctPrincipal() {
      return sctPrincipal;
  }

  public void setSctPrincipal(String sctPrincipal) {
      this.sctPrincipal = sctPrincipal;
  }

  public String getSctReference() {
      return sctReference;
  }

  public void setSctReference(String sctReference) {
      this.sctReference = sctReference;
  }

  public String getAna() {
      return ana;
  }

  public void setAna(String ana) {
      this.ana = ana;
  }

}
