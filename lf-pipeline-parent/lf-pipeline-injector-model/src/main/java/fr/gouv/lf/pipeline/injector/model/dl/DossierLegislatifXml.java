package fr.gouv.lf.pipeline.injector.model.dl;

import java.util.Date;

public class DossierLegislatifXml {

  private String id;
  private String ancienId;
  private String origine;
  private String url;
  private String nature;

  private String idTexte1;
  private String idTexte2;
  private String idTexte3;
  private String idTexte4;
  private String idTexte5;
  private String titre;
  private String type;
  private Date dateCreation;
  private Date dateDerniereModification;

  private LegislatureXml legislature;

  private String libelleTexte1;
  private String libelleTexte2;
  private String libelleTexte3;
  private String libelleTexte4;
  private String libelleTexte5;
  private String echeancier;
  private String dateMajEcheancier;
  private String exposeMotif;
  private String contenuDossier1;
  private String contenuDossier2;
  private String contenuDossier3;
  private String contenuDossier4;
  private String contenuDossier5;
  private ArborescenceXml arborescence;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getAncienId() {
      return ancienId;
  }

  public void setAncienId(String ancienId) {
      this.ancienId = ancienId;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getIdTexte1() {
      return idTexte1;
  }

  public void setIdTexte1(String idTexte1) {
      this.idTexte1 = idTexte1;
  }

  public String getIdTexte2() {
      return idTexte2;
  }

  public void setIdTexte2(String idTexte2) {
      this.idTexte2 = idTexte2;
  }

  public String getIdTexte3() {
      return idTexte3;
  }

  public void setIdTexte3(String idTexte3) {
      this.idTexte3 = idTexte3;
  }

  public String getIdTexte4() {
      return idTexte4;
  }

  public void setIdTexte4(String idTexte4) {
      this.idTexte4 = idTexte4;
  }

  public String getIdTexte5() {
      return idTexte5;
  }

  public void setIdTexte5(String idTexte5) {
      this.idTexte5 = idTexte5;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public Date getDateCreation() {
      return dateCreation;
  }

  public void setDateCreation(Date dateCreation) {
      this.dateCreation = dateCreation;
  }

  public Date getDateDerniereModification() {
      return dateDerniereModification;
  }

  public void setDateDerniereModification(Date dateDerniereModification) {
      this.dateDerniereModification = dateDerniereModification;
  }

  public LegislatureXml getLegislature() {
      return legislature;
  }

  public void setLegislature(LegislatureXml legislature) {
      this.legislature = legislature;
  }

  public String getLibelleTexte1() {
      return libelleTexte1;
  }

  public void setLibelleTexte1(String libelleTexte1) {
      this.libelleTexte1 = libelleTexte1;
  }

  public String getLibelleTexte2() {
      return libelleTexte2;
  }

  public void setLibelleTexte2(String libelleTexte2) {
      this.libelleTexte2 = libelleTexte2;
  }

  public String getLibelleTexte3() {
      return libelleTexte3;
  }

  public void setLibelleTexte3(String libelleTexte3) {
      this.libelleTexte3 = libelleTexte3;
  }

  public String getLibelleTexte4() {
      return libelleTexte4;
  }

  public void setLibelleTexte4(String libelleTexte4) {
      this.libelleTexte4 = libelleTexte4;
  }

  public String getLibelleTexte5() {
      return libelleTexte5;
  }

  public void setLibelleTexte5(String libelleTexte5) {
      this.libelleTexte5 = libelleTexte5;
  }

  public String getEcheancier() {
      return echeancier;
  }

  public void setEcheancier(String echeancier) {
      this.echeancier = echeancier;
  }

  public String getDateMajEcheancier() {return dateMajEcheancier;}

  public void setDateMajEcheancier(String dateMajEcheancier) {this.dateMajEcheancier = dateMajEcheancier;}

  public String getExposeMotif() {
      return exposeMotif;
  }

  public void setExposeMotif(String exposeMotif) {
      this.exposeMotif = exposeMotif;
  }

  public String getContenuDossier1() {
      return contenuDossier1;
  }

  public void setContenuDossier1(String contenuDossier1) {
      this.contenuDossier1 = contenuDossier1;
  }

  public String getContenuDossier2() {
      return contenuDossier2;
  }

  public void setContenuDossier2(String contenuDossier2) {
      this.contenuDossier2 = contenuDossier2;
  }

  public String getContenuDossier3() {
      return contenuDossier3;
  }

  public void setContenuDossier3(String contenuDossier3) {
      this.contenuDossier3 = contenuDossier3;
  }

  public String getContenuDossier4() {
      return contenuDossier4;
  }

  public void setContenuDossier4(String contenuDossier4) {
      this.contenuDossier4 = contenuDossier4;
  }

  public String getContenuDossier5() {
      return contenuDossier5;
  }

  public void setContenuDossier5(String contenuDossier5) {
      this.contenuDossier5 = contenuDossier5;
  }

  public ArborescenceXml getArborescence() {
      return arborescence;
  }

  public void setArborescence(ArborescenceXml arborescence) {
      this.arborescence = arborescence;
  }

}
