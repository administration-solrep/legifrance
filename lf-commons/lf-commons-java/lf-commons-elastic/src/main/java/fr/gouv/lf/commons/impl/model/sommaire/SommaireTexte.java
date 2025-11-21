package fr.gouv.lf.commons.impl.model.sommaire;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;

public class SommaireTexte implements IIdentifiable {

  private String id;
  private String cid;
  private String title;
  private String nature;
  private Date dateDebutVersion;
  private Date dateFinVersion;
  private Date dateParution;
  private Date modifDate;
  private String etat;
  private String jorfText;
  private String numParution;
  private List<SectionSommaire> sections = new ArrayList<>();
  private List<ArticleSommaire> articles = new ArrayList<>();

  public SommaireTexte() {
      super();
  }

  public SommaireTexte(TexteSimple texte, Date dateDebutVersion) {
      this.id = texte.getId();
      this.cid = texte.getCid();
      this.etat = texte.getEtat();
      this.title = texte.getTitreLong();
      this.nature = texte.getNature();
      this.dateDebutVersion = dateDebutVersion;
      this.dateFinVersion = texte.getDateFin();
      this.dateParution = texte.getDatePubli();
      this.modifDate = texte.getDateDerniereModif();
      this.jorfText = texte.getOriginePubli();
      this.numParution = texte.getNumParution();
  }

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
  public String getNature() {
      return nature;
  }
  public void setNature(String nature) {
      this.nature = nature;
  }
  public Date getDateDebutVersion() {
      return dateDebutVersion;
  }
  public void setDateDebutVersion(Date dateDebutVersion) {
      this.dateDebutVersion = dateDebutVersion;
  }
  public Date getDateFinVersion() {
      return dateFinVersion;
  }
  public void setDateFinVersion(Date dateFinVersion) {
      this.dateFinVersion = dateFinVersion;
  }
  public String getEtat() {
      return etat;
  }
  public void setEtat(String etat) {
      this.etat = etat;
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
  public Date getModifDate() {
      return modifDate;
  }
  public void setModifDate(Date modifDate) {
      this.modifDate = modifDate;
  }
  public Date getDateParution() {
      return dateParution;
  }
  public void setDateParution(Date dateParution) {
      this.dateParution = dateParution;
  }
  public String getJorfText() {
      return jorfText;
  }
  public void setJorfText(String jorfText) {
      this.jorfText = jorfText;
  }
  public String getNumParution() {
      return numParution;
  }
  public void setNumParution(String numParution) {
      this.numParution = numParution;
  }
}
