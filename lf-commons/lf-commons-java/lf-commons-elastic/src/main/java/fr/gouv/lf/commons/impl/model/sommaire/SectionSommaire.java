package fr.gouv.lf.commons.impl.model.sommaire;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SectionSommaire {

  private String id;
  private String cid;
  private String title;
  private String etat;
  private long ordre;
  private Date dateDebut;
  private Date dateFin;
  private String commentaire;
  private List<SectionSommaire> sections = new ArrayList<>();
  private List<ArticleSommaire> articles = new ArrayList<>();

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
  public long getOrdre() {
      return ordre;
  }
  public void setOrdre(long ordre) {
      this.ordre = ordre;
  }
  public String getEtat() {
      return etat;
  }
  public void setEtat(String etat) {
      this.etat = etat;
  }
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
  public List<SectionSommaire> getSections() {
      return sections;
  }
  public void setSections(List<SectionSommaire> sections) {
      this.sections = sections;
  }
  public List<ArticleSommaire> getArticles() {
      return articles;
  }
  public void setArticles(List<ArticleSommaire> articles) {
      this.articles = articles;
  }
  public String getCommentaire() {
    return commentaire;
  }
  public void setCommentaire(String commentaire) {
    this.commentaire = commentaire;
  }



}
