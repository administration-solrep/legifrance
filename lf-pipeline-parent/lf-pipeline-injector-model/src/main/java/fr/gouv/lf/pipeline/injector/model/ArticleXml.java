package fr.gouv.lf.pipeline.injector.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.impl.model.article.Context;
import fr.gouv.lf.pipeline.injector.model.article.ArticleConteneurXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienCitationXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienConcordeXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienModificationXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleTexteXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleVersionXml;

public class ArticleXml {

  // Commun
  private String id;
  private String origine;
  private String nature;

  // Meta spécifique
  // Meta Article
  private String num;
  private String versionArticle;
  private String etat;
  private Long ordre;
  private Date dateDebut;
  private Date dateFin;
  private Date dateDebutExtension;
  private Date dateFinExtension;
  private String type;
  private String inap;
  private List<ArticleLienModificationXml> liensModification = new ArrayList<>();
  private List<ArticleLienCitationXml> liensCitation = new ArrayList<>();
  private List<ArticleLienConcordeXml> liensConcorde = new ArrayList<>();
  private List<LienXml> liensAutre = new ArrayList<>();
  private Context context = new Context();
  private String cid;
  private String sectionParentCid;
  private String sectionParentId;
  private String sectionParentTitre;
  private String infosComplementaires;
  private String infosComplementairesHtml;
  private String infosRestructurationBranche;
  private String infosRestructurationBrancheHtml;

  // Contexte
  private List<ArticleTexteXml> textes = new ArrayList<>();

  // Texte
  private String texte;
  private String texteHtml;

  private String nota;
  private String notaHtml;

  // Spécifique KALI
  // Meta Spécifique
  private List<String> calipsos = new ArrayList<>();
  private String conditionDiffere;
  private String historique;
  private String surtitre;

  // TODO - OJT - 20180219 - classer ces attributs
  // Si les champs sont spécifiques à un fond ou s'ils sont communs à tous
  private List<String> activitePro = new ArrayList<>();
  private List<String> numeroBrochure = new ArrayList<>();
  private String numeroBo;
  private String idEli;
  private String idEliAlias;
  private List<ArticleConteneurXml> conteneurs = new ArrayList<>();
  private List<ArticleVersionXml> versions = new ArrayList<>();
  private String versionPrecedente;

  private String renvoi;



  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getVersionArticle() {
      return versionArticle;
  }

  public void setVersionArticle(String versionArticle) {
      this.versionArticle = versionArticle;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public Long getOrdre() {
      return ordre;
  }

  public void setOrdre(Long ordre) {
      this.ordre = ordre;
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

  public Date getDateDebutExtension() {
      return dateDebutExtension;
  }

  public void setDateDebutExtension(Date dateDebutExtension) {
      this.dateDebutExtension = dateDebutExtension;
  }

  public Date getDateFinExtension() {
      return dateFinExtension;
  }

  public void setDateFinExtension(Date dateFinExtension) {
      this.dateFinExtension = dateFinExtension;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getInap() {
      return inap;
  }

  public void setInap(String inap) {
      this.inap = inap;
  }

  public List<ArticleTexteXml> getTextes() {
      return textes;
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

  public String getNota() {
      return nota;
  }

  public void setNota(String nota) {
      this.nota = nota;
  }

  public String getNotaHtml() {
      return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
      this.notaHtml = notaHtml;
  }

  public List<String> getCalipsos() {
      return calipsos;
  }

  public List<String> getActivitePro() {
      return activitePro;
  }

  public List<String> getNumeroBrochure() {
      return numeroBrochure;
  }

  public String getNumeroBo() {
      return numeroBo;
  }

  public void setNumeroBo(String numeroBo) {
      this.numeroBo = numeroBo;
  }

  public String getIdEli() {
      return idEli;
  }

  public void setIdEli(String idEli) {
      this.idEli = idEli;
  }

  public String getIdEliAlias() {
      return idEliAlias;
  }

  public void setIdEliAlias(String idEliAlias) {
      this.idEliAlias = idEliAlias;
  }

  public List<ArticleConteneurXml> getConteneurs() {
      return conteneurs;
  }

  public List<ArticleVersionXml> getVersions() {
      return versions;
  }

  public List<ArticleLienModificationXml> getLiensModification() {
      return liensModification;
  }

  public Context getContext() {
      return context;
  }

  public void setContext(Context context) {
      this.context = context;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public List<ArticleLienCitationXml> getLiensCitation() {
      return liensCitation;
  }

  public List<ArticleLienConcordeXml> getLiensConcorde() {
      return liensConcorde;
  }

  public List<LienXml> getLiensAutre() {
      return liensAutre;
  }

  public String getVersionPrecedente() {
      return versionPrecedente;
  }

  public void setVersionPrecedente(String versionPrecedente) {
      this.versionPrecedente = versionPrecedente;
  }

  public String getSectionParentCid() {
      return sectionParentCid;
  }

  public void setSectionParentCid(String sectionParentCid) {
      this.sectionParentCid = sectionParentCid;
  }

  public String getSectionParentId() {
      return sectionParentId;
  }

  public void setSectionParentId(String sectionParentId) {
      this.sectionParentId = sectionParentId;
  }

  public String getSectionParentTitre() {
      return sectionParentTitre;
  }

  public void setSectionParentTitre(String sectionParentTitre) {
      this.sectionParentTitre = sectionParentTitre;
  }

  public String getConditionDiffere() {
      return conditionDiffere;
  }

  public void setConditionDiffere(String conditionDiffere) {
      this.conditionDiffere = conditionDiffere;
  }

  public String getHistorique() {
      return historique;
  }

  public void setHistorique(String historique) {
      this.historique = historique;
  }

  public String getSurtitre() {
      return surtitre;
  }

  public void setSurtitre(String surtitre) {
      this.surtitre = surtitre;
  }

  public String getRenvoi() {
    return renvoi;
  }

  public void setRenvoi(String renvoi) {
    this.renvoi = renvoi;
  }

  public String getInfosComplementaires() { return infosComplementaires; }

  public void setInfosComplementaires(String infosComplementaires) { this.infosComplementaires = infosComplementaires; }

  public String getInfosComplementairesHtml() { return infosComplementairesHtml; }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) { this.infosComplementairesHtml = infosComplementairesHtml; }

  public String getInfosRestructurationBranche() { return infosRestructurationBranche; }

  public void setInfosRestructurationBranche(String infosRestructurationBranche) { this.infosRestructurationBranche = infosRestructurationBranche; }

  public String getInfosRestructurationBrancheHtml() { return infosRestructurationBrancheHtml; }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) { this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml; }
}
