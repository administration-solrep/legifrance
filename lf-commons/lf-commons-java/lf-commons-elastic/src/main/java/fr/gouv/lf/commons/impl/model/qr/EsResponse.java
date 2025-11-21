package fr.gouv.lf.commons.impl.model.qr;

import java.util.Date;

public class EsResponse {

  private EsMinistere ministere;
  private EsMinistere ministereReponse;

  private String publicationType;
  private String parutionID;
  private String texteID;
  private String nomLot;
  private Date dateParution;
  private String validite;
  private String etat;
  private String type;
  private String numeroJo;

  private String texteReponse;
  private String texteReponseHtml;

  public EsMinistere getMinistere() {
      return ministere;
  }

  public void setMinistere(EsMinistere ministere) {
      this.ministere = ministere;
  }

  public EsMinistere getMinistereReponse() {
      return ministereReponse;
  }

  public void setMinistereReponse(EsMinistere ministereReponse) {
      this.ministereReponse = ministereReponse;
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

  public String getTexteReponse() {
      return texteReponse;
  }

  public void setTexteReponse(String texteReponse) {
      this.texteReponse = texteReponse;
  }

  public String getTexteReponseHtml() {
      return texteReponseHtml;
  }

  public void setTexteReponseHtml(String texteReponseHtml) {
      this.texteReponseHtml = texteReponseHtml;
  }

}
