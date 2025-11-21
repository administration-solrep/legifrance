package fr.gouv.lf.commons.impl.model.qr;

import java.util.Date;

public class EsQuestion {

  private EsMinistere ministere;
  private EsMinistere ministereInterroge;

  private EsDepute depute;

  private String publicationType;
  private String parutionID;
  private String texteID;
  private String nomLot;
  private Date dateParution;
  private String validite;
  private String etat;
  private String type;
  private String numeroJo;
  private String numeroDeDepot;
  private String rubriquePrincipale;
  private String analyse;

  private String texteQuestion;
  private String texteQuestionHtml;

  public EsMinistere getMinistere() {
      return ministere;
  }

  public void setMinistere(EsMinistere ministere) {
      this.ministere = ministere;
  }

  public EsMinistere getMinistereInterroge() {
      return ministereInterroge;
  }

  public void setMinistereInterroge(EsMinistere ministereInterroge) {
      this.ministereInterroge = ministereInterroge;
  }

  public EsDepute getDepute() {
      return depute;
  }

  public void setDepute(EsDepute depute) {
      this.depute = depute;
  }

  public String getPublicationType() {
      return publicationType;
  }

  public void setPublicationType(String publicationType) {
      this.publicationType = publicationType;
  }

  public String getParutionID() {
      return parutionID;
  }

  public void setParutionID(String parutionID) {
      this.parutionID = parutionID;
  }

  public String getTexteID() {
      return texteID;
  }

  public void setTexteID(String texteID) {
      this.texteID = texteID;
  }

  public String getNomLot() {
      return nomLot;
  }

  public void setNomLot(String nomLot) {
      this.nomLot = nomLot;
  }

  public Date getDateParution() {
      return dateParution;
  }

  public void setDateParution(Date dateParution) {
      this.dateParution = dateParution;
  }

  public String getValidite() {
      return validite;
  }

  public void setValidite(String validite) {
      this.validite = validite;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getNumeroJo() {
      return numeroJo;
  }

  public void setNumeroJo(String numeroJo) {
      this.numeroJo = numeroJo;
  }

  public String getNumeroDeDepot() {
      return numeroDeDepot;
  }

  public void setNumeroDeDepot(String numeroDeDepot) {
      this.numeroDeDepot = numeroDeDepot;
  }

  public String getRubriquePrincipale() {
      return rubriquePrincipale;
  }

  public void setRubriquePrincipale(String rubriquePrincipale) {
      this.rubriquePrincipale = rubriquePrincipale;
  }

  public String getAnalyse() {
      return analyse;
  }

  public void setAnalyse(String analyse) {
      this.analyse = analyse;
  }

  public String getTexteQuestion() {
      return texteQuestion;
  }

  public void setTexteQuestion(String texteQuestion) {
      this.texteQuestion = texteQuestion;
  }

  public String getTexteQuestionHtml() {
      return texteQuestionHtml;
  }

  public void setTexteQuestionHtml(String texteQuestionHtml) {
      this.texteQuestionHtml = texteQuestionHtml;
  }

}
