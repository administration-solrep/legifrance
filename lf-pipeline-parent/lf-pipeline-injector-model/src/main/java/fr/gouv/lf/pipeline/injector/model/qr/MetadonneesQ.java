package fr.gouv.lf.pipeline.injector.model.qr;

public class MetadonneesQ {

  private String idQuestion;
  private String numeroDeDepot;
  private Ministere ministereInterroge;
  private Depute depute;
  private String rubrique;
  private String analyse;
  private ReferencePublicationQuestion referencePublicationQuestion;
  private String texte;
  private String texteHtml;
  private String texteSuppQuestion;

  public String getIdQuestion() {
      return idQuestion;
  }

  public void setIdQuestion(String idQuestion) {
      this.idQuestion = idQuestion;
  }

  public String getNumeroDeDepot() {
      return numeroDeDepot;
  }

  public void setNumeroDeDepot(String numeroDeDepot) {
      this.numeroDeDepot = numeroDeDepot;
  }

  public Ministere getMinistereInterroge() {
      return ministereInterroge;
  }

  public void setMinistereInterroge(Ministere ministereInterroge) {
      this.ministereInterroge = ministereInterroge;
  }

  public Depute getDepute() {
      return depute;
  }

  public void setDepute(Depute depute) {
      this.depute = depute;
  }

  public String getRubrique() {
      return rubrique;
  }

  public void setRubrique(String rubrique) {
      this.rubrique = rubrique;
  }

  public String getAnalyse() {
      return analyse;
  }

  public void setAnalyse(String analyse) {
      this.analyse = analyse;
  }

  public ReferencePublicationQuestion getReferencePublicationQuestion() {
      return referencePublicationQuestion;
  }

  public void setReferencePublicationQuestion(
        ReferencePublicationQuestion referencePublicationQuestion) {
      this.referencePublicationQuestion = referencePublicationQuestion;
  }

  public String getTexte() {
      return texte;
  }

  public void setTexte(String texte) {
      this.texte = texte;
  }

  public String getTexteHtml() {
      return texteHtml;
  }

  public void setTexteHtml(String texteHtml) {
      this.texteHtml = texteHtml;
  }

  public String getTexteSuppQuestion() {
      return texteSuppQuestion;
  }

  public void setTexteSuppQuestion(String texteSuppQuestion) {
      this.texteSuppQuestion = texteSuppQuestion;
  }

}
