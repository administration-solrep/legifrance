/**
 *
 */
package fr.gouv.lf.engine.api.model.response.consult;

import java.util.Date;
import java.util.List;

/**
 *
 */
public class EsSection {
  private String id;
  private String cid;
  private String title;
  private Integer order;
  private String state;
  private String renvoi;
  private String renvoiNum;
  private String commentaire;
  private Date dateDebut;
  private Date dateFin;
  private String notaHtml;
  private List<String> notaSectionsAafficher;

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
  public Integer getOrder() {
    return order;
  }
  public void setOrder(Integer order) {
    this.order = order;
  }
  public String getState() {
    return state;
  }
  public void setState(String state) {
    this.state = state;
  }
  public String getCommentaire() {
    return commentaire;
  }
  public void setCommentaire(String commentaire) {
    this.commentaire = commentaire;
  }
  public String getRenvoi() { return renvoi;}
  public void setRenvoi(String renvoi) {
    this.renvoi = renvoi;
  }
  public String getRenvoiNum() { return renvoiNum; }
  public void setRenvoiNum(String renvoiNum) { this.renvoiNum = renvoiNum; }

  public Date getDateDebut() {
    return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
    this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
    return dateFin;
  }

  public void setDateFin(Date dateFin) {
    this.dateFin = dateFin;
  }

  public String getNotaHtml() {
    return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
    this.notaHtml = notaHtml;
  }

  public List<String> getNotaSectionsAafficher() {
    return notaSectionsAafficher;
  }

  public void setNotaSectionsAafficher(List<String> notaSectionsAafficher) { this.notaSectionsAafficher = notaSectionsAafficher; }
}
