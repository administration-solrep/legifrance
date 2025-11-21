package fr.gouv.lf.pipeline.injector.model.texte;

public class TexteSignataireKaliXml {

  private String faitA;
  private String patron;
  private String syndic;
  private String adhesion;
  private String denonciation;
  private String signExt;
  private String execution;

  public String getFaitA() {
      return faitA;
  }

  public void setFaitA(String faitA) {
      this.faitA = faitA;
  }

  public String getPatron() {
      return patron;
  }

  public void setPatron(String patron) {
      this.patron = patron;
  }

  public String getSyndic() {
      return syndic;
  }

  public void setSyndic(String syndic) {
      this.syndic = syndic;
  }

  public String getAdhesion() {
      return adhesion;
  }

  public void setAdhesion(String adhesion) {
      this.adhesion = adhesion;
  }

  public String getDenonciation() {
      return denonciation;
  }

  public void setDenonciation(String denonciation) {
      this.denonciation = denonciation;
  }

  public String getSignExt() {
      return signExt;
  }

  public void setSignExt(String signExt) {
      this.signExt = signExt;
  }

  public String getExecution() {
      return execution;
  }

  public void setExecution(String execution) {
      this.execution = execution;
  }

}
