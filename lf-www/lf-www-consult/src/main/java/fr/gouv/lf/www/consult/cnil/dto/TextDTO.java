package fr.gouv.lf.www.consult.cnil.dto;

import java.util.Date;

public class TextDTO {

  private String id;
  private String cid;
  private String title;
  private String html;
  private Date modifDate;
  private Boolean dereferenced;
  private String nor;
  private String numDeliberation;
  private String natureDeliberation;
  private Date datePublication;
  private String etat;
  private String titreLong;


  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getHtml() {
      return html;
  }

  public void setHtml(String html) {
      this.html = html;
  }

  public Date getModifDate() {
      return modifDate;
  }

  public void setModifDate(Date modifDate) {
      this.modifDate = modifDate;
  }

  public Boolean getDereferenced() {
      return dereferenced;
  }

  public void setDereferenced(Boolean dereferenced) {
      this.dereferenced = dereferenced;
  }

  public String getNor() {
    return nor;
  }

  public void setNor(String nor) {
    this.nor = nor;
  }

  public String getNumDeliberation() {
    return numDeliberation;
  }

  public void setNumDeliberation(String numDeliberation) {
    this.numDeliberation = numDeliberation;
  }

  public String getNatureDeliberation() {
    return natureDeliberation;
  }

  public void setNatureDeliberation(String natureDeliberation) {
    this.natureDeliberation = natureDeliberation;
  }

  public Date getDatePublication() {
    return datePublication;
  }

  public void setDatePublication(Date datePublication) {
    this.datePublication = datePublication;
  }

  public String getEtat() {
    return etat;
  }

  public void setEtat(String etat) {
    this.etat = etat;
  }

  public String getTitreLong() {
    return titreLong;
  }

  public void setTitreLong(String titreLong) {
    this.titreLong = titreLong;
  }

}
