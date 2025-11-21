package fr.gouv.lf.commons.impl.model.article;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class FlatArticle {

  // Metadonnee articles
  protected String id;
  protected String cid;
  protected String type;
  protected String titre;
  protected String contenu;
  protected String contenuHtml;
  protected String num;
  protected String idEli;
  protected String idEliAlias;
  protected String origine;
  protected String nature;
  protected String versionArticle;
  protected String etat;
  protected Date dateDebut;
  protected Date dateFin;
  protected Date dateDebutExtension;
  protected Date dateFinExtension;
  protected String inap; // on n'indexe pas quand INAP=1
  protected List<String> calipsos = new ArrayList<>();
  private String conditionDiffere;
  protected String nota;
  protected String notaHtml;
  protected List<String> activitePro = new ArrayList<>();
  protected List<String> numeroBrochure = new ArrayList<>();
  protected List<Conteneur> conteneurs = new ArrayList<>();
  protected long ordre;
  protected String lastModificatorTitle;
  protected String lastModificatorCid;
  protected Date lastModificatorDate;
  protected String historique;
  protected String surtitre;

  // Nouvelles metadonnées
  protected String path;
  protected List<String> pathTitle = new ArrayList<>();
  protected List<Long> pathOrder = new ArrayList<>();
  protected List<String> pathCid = new ArrayList<>();
  protected List<String> pathState = new ArrayList<>();
  protected List<String> pathRenvoi = new ArrayList<>();
  protected List<String> pathRenvoiNum = new ArrayList<>();
  protected List<Date> sectionsDateDebut = new ArrayList<>();
  protected List<Date> sectionsDateFin = new ArrayList<>();
  protected List<String> sectionsNota = new ArrayList<>();
  protected List<String> sectionsNotaHtml = new ArrayList<>();
  protected List<String> notaSectionsAafficher = new ArrayList<>();

  protected List<LienCitation> lienCitations = new ArrayList<>();
  protected List<LienCitation> lienCodeCitations = new ArrayList<>();
  protected List<LienCitation> lienTexteCitations = new ArrayList<>();
  protected List<LienConcorde> lienConcordes = new ArrayList<>();
  protected List<LienModification> lienModifications = new ArrayList<>();
  protected Boolean isMultipleVersions = false;

  protected String sectionParentCid;
  protected String sectionParentId;
  protected String sectionParentTitre;

  protected String titreLongTexte;
  protected String renvoi;

  private String infosRestructurationBranche;
  private String infosRestructurationBrancheHtml;
  private String infosComplementaires;
  private String infosComplementairesHtml;

  public FlatArticle() {
  }

  public FlatArticle(Article article) {
      this.id = article.getId();
      this.cid = article.getCid();
      this.type = article.getType();
      this.titre = "Article n° " + article.getNum();

      if (article.getInap() != null && "1".equals(article.getInap())) {
        String texteHtml = article.getTexteHtml().replaceAll(
              "<a href='(\\/\\w+\\/\\w+)+\\/[0-9]+'>( )?\"Accès protégé\"( )?<\\/a>.",
              " cliquant sur le lien ci-dessous : ");
        article.setTexteHtml(texteHtml);
        article.setTexte(article.getTexte().replaceAll(" \"Accès protégé\" .",
              " cliquant sur le lien ci-dessous : "));

      }

      this.contenu = article.getTexte();
      this.contenuHtml = article.getTexteHtml();
      this.num = article.getNum();

      this.idEli = article.getIdEli();
      this.idEliAlias = article.getIdEliAlias();
      this.origine = article.getOrigine();
      this.nature = article.getNature();
      this.versionArticle = article.getVersionArticle();
      this.etat = article.getEtat();
      this.dateDebut = article.getDateDebut();
      this.dateFin = article.getDateFin();
      this.dateDebutExtension = article.getDateDebutExtension();
      this.dateFinExtension = article.getDateFinExtension();
      this.inap = article.getInap();
      this.calipsos = article.getCalipsos();
      this.nota = article.getNota();
      this.notaHtml = article.getNotaHtml();
      this.activitePro = article.getActivitePro();
      this.numeroBrochure = article.getNumeroBrochure();
      this.ordre = article.getOrdre();
      this.sectionParentCid = article.getSectionParentCid();
      this.sectionParentId = article.getSectionParentId();
      this.sectionParentTitre = article.getSectionParentTitre();
      this.conditionDiffere = article.getConditionDiffere();
      this.historique = article.getHistorique();
      this.surtitre = article.getSurtitre();

      this.lienModifications.addAll(article.getLienModifications());
      this.isMultipleVersions = article.getArticleVersions().size() > 1;

      if (article.getId().startsWith("KALI")) {
        for (LienCitation citation : article.getLienCitations()) {
            if ("CODE".equalsIgnoreCase(citation.getNatureText())) {
              lienCodeCitations.add(citation);
            } else if (LODANature.LOI.toString().equalsIgnoreCase(citation.getNatureText())
                  || LODANature.ORDONNANCE.toString().equalsIgnoreCase(citation.getNatureText())
                  || LODANature.DECRET.toString().equalsIgnoreCase(citation.getNatureText())
                  || LODANature.ARRETE.toString().equalsIgnoreCase(citation.getNatureText())) {
              lienTexteCitations.add(citation);
            }
        }
      }

      this.lienCitations.addAll(article.getLienCitations());

      this.conteneurs.addAll(article.getConteneurs());
      this.renvoi = article.getRenvoi();

      this.infosRestructurationBranche = article.getInfosRestructurationBranche();
      this.infosRestructurationBrancheHtml = article.getInfosRestructurationBrancheHtml();
      this.infosComplementaires = article.getInfosComplementaires();
      this.infosComplementairesHtml = article.getInfosComplementairesHtml();
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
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

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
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

  public String getInap() {
      return inap;
  }

  public void setInap(String inap) {
      this.inap = inap;
  }

  public List<String> getCalipsos() {
      return calipsos;
  }

  public void setCalipsos(List<String> calipsos) {
      this.calipsos = calipsos;
  }

  public String getNota() {
      return nota;
  }

  public void setNota(String nota) {
      this.nota = nota;
  }

  public List<String> getActivitePro() {
      return activitePro;
  }

  public void setActivitePro(List<String> activitePro) {
      this.activitePro = activitePro;
  }

  public List<String> getNumeroBrochure() {
      return numeroBrochure;
  }

  public void setNumeroBrochure(List<String> numeroBrochure) {
      this.numeroBrochure = numeroBrochure;
  }

  public List<Conteneur> getConteneurs() {
      return conteneurs;
  }

  public void setConteneurs(List<Conteneur> conteneurs) {
      this.conteneurs = conteneurs;
  }

  public String getPath() {
      return path;
  }

  public void setPath(String path) {
      this.path = path;
  }

  public List<String> getPathTitle() {
      return pathTitle;
  }

  public void setPathTitle(List<String> pathTitle) {
      this.pathTitle = pathTitle;
  }

  public List<Long> getPathOrder() {
      return pathOrder;
  }

  public void setPathOrder(List<Long> pathOrder) {
      this.pathOrder = pathOrder;
  }

  public List<String> getPathCid() {
      return pathCid;
  }

  public void setPathCid(List<String> pathCid) {
      this.pathCid = pathCid;
  }

  public List<String> getPathState() {
      return pathState;
  }

  public void setPathState(List<String> pathState) {
      this.pathState = pathState;
  }

  public List<String> getPathRenvoi() {
      return pathRenvoi;
  }

  public void setPathRenvoi(List<String> pathRenvoi) {
      this.pathRenvoi = pathRenvoi;
  }

  public List<String> getPathRenvoiNum() {
      return pathRenvoiNum;
  }

  public void setPathRenvoiNum(List<String> pathRenvoiNum) {
      this.pathRenvoiNum = pathRenvoiNum;
  }

  public List<Date> getSectionsDateDebut() {
      return sectionsDateDebut;
  }

  public void setSectionsDateDebut(List<Date> sectionsDateDebut) {
      this.sectionsDateDebut = sectionsDateDebut;
  }

  public List<Date> getSectionsDateFin() {
      return sectionsDateFin;
  }

  public void setSectionsDateFin(List<Date> sectionsDateFin) {
      this.sectionsDateFin = sectionsDateFin;
  }

  public List<String> getSectionsNota() {
      return sectionsNota;
  }

  public void setSectionsNota(List<String> sectionsNota) {
      this.sectionsNota = sectionsNota;
  }

  public List<String> getSectionsNotaHtml() {
      return sectionsNotaHtml;
  }

  public void setSectionsNotaHtml(List<String> sectionsNotaHtml) {
      this.sectionsNotaHtml = sectionsNotaHtml;
  }

  public List<String> getNotaSectionsAafficher() { return notaSectionsAafficher; }

  public void setNotaSectionsAafficher(List<String> notaSectionsAafficher) { this.notaSectionsAafficher = notaSectionsAafficher; }

  public List<LienCitation> getLienCitations() {
      return lienCitations;
  }

  public List<LienConcorde> getLienConcordes() {
      return lienConcordes;
  }

  public List<LienModification> getLienModifications() {
      return lienModifications;
  }

  public void setLienModifications(List<LienModification> lienModifications) {
      this.lienModifications = lienModifications;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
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

  public long getOrdre() {
      return ordre;
  }

  public void setOrdre(long ordre) {
      this.ordre = ordre;
  }

  public String getNotaHtml() {
      return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
      this.notaHtml = notaHtml;
  }

  public String getLastModificatorTitle() {
      return lastModificatorTitle;
  }

  public void setLastModificatorTitle(String lastModificatorTitle) {
      this.lastModificatorTitle = lastModificatorTitle;
  }

  public String getLastModificatorCid() {
      return lastModificatorCid;
  }

  public void setLastModificatorCid(String lastModificatorCid) {
      this.lastModificatorCid = lastModificatorCid;
  }

  public Date getLastModificatorDate() {
      return lastModificatorDate;
  }

  public void setLastModificatorDate(Date lastModificatorDate) {
      this.lastModificatorDate = lastModificatorDate;
  }

  public Boolean getIsMultipleVersions() {
      return isMultipleVersions;
  }

  public void setIsMultipleVersions(Boolean isMultipleVersions) { this.isMultipleVersions = isMultipleVersions;}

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

  public List<LienCitation> getLienCodeCitations() {
      return lienCodeCitations;
  }

  public List<LienCitation> getLienTexteCitations() {
      return lienTexteCitations;
  }

  public String getTitreLongTexte() {
      return titreLongTexte;
  }

  public void setTitreLongTexte(String titreLongTexte) {
      this.titreLongTexte = titreLongTexte;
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

  public String getInfosRestructurationBranche() { return infosRestructurationBranche; }

  public void setInfosRestructurationBranche(String infosRestructurationBranche) { this.infosRestructurationBranche = infosRestructurationBranche; }

  public String getInfosRestructurationBrancheHtml() { return infosRestructurationBrancheHtml; }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) { this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml; }

  public String getInfosComplementaires() { return infosComplementaires; }

  public void setInfosComplementaires(String infosComplementaires) { this.infosComplementaires = infosComplementaires; }

  public String getInfosComplementairesHtml() { return infosComplementairesHtml; }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) { this.infosComplementairesHtml = infosComplementairesHtml; }
}
