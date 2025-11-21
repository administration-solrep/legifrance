package fr.gouv.lf.pipeline.injector.model.qr;

import java.util.Date;

public class Question {
  private Ministere ministere;

  // Question
  private String publicationType;
  private String parutionID;
  private String texteID;
  private String nomLot;
  private Date dateParution; // 2018-03-13
  private String dateParutionLitterale;
  private String validite;
  private String etat;
  private String libelleType;
  private String type;
  private String numeroJo;
  private String numeroDeDepot;
  private Ministere ministereInterroge;
  private Depute depute;
  private String rubriquePrincipale;
  private String analyse;
  private String contenu;
  private String contenuHtml;

  public Ministere getMinistere() {
      return ministere;
  }

  public void setMinistere(Ministere ministere) {
      this.ministere = ministere;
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

  public String getDateParutionLitterale() {
      return dateParutionLitterale;
  }

  public void setDateParutionLitterale(String dateParutionLitterale) {
      this.dateParutionLitterale = dateParutionLitterale;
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

  public String getLibelleType() {
      return libelleType;
  }

  public void setLibelleType(String libelleType) {
      this.libelleType = libelleType;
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

  public String getContenu() {
      return contenu;
  }

  public void setContenu(String contenu) {
      this.contenu = contenu;
  }

  public String getContenuHtml() {
      return contenuHtml;
  }

  public void setContenuHtml(String contenuHtml) {
      this.contenuHtml = contenuHtml;
  }

}
