package fr.gouv.lf.www.consult.juri.dto;

import java.util.Date;

public class TextAdminDTO extends TextDTO{


  private String juridiction;
  private String formation;
  private String publication;
  private String president;
  private String rapporteur;
  private String commissaire;
  private String avocats;
  private String abstrats;
  private String resume;
  private Date dateLecture;
  private String citation;
  private String nature;
  private String origine;

  public String getJuridiction() {
      return juridiction;
  }

  public void setJuridiction(String juridiction) {
      this.juridiction = juridiction;
  }

  public String getFormation() {
      return formation;
  }

  public void setFormation(String formation) {
      this.formation = formation;
  }

  public String getPublication() {
      String retour= "";
      if("A".equalsIgnoreCase(publication)) {
        retour =  "Publié au recueil Lebon";
      }else if("B".equalsIgnoreCase(publication)) {
        retour =  "Mentionné dans les tables du recueil Lebon";
      }else if("C".equalsIgnoreCase(publication)) {
        retour =  "Inédit au recueil Lebon";
      }else {
        retour = "Non publié au bulletin";
      }
      return retour;
  }

  public void setPublication(String publication) {
      this.publication = publication;
  }

  public String getPresident() {
      return president;
  }

  public void setPresident(String president) {
      this.president = president;
  }

  public String getRapporteur() {
      return rapporteur;
  }

  public void setRapporteur(String rapporteur) {
      this.rapporteur = rapporteur;
  }

  public String getCommissaire() {
      return commissaire;
  }

  public void setCommissaire(String commissaire) {
      this.commissaire = commissaire;
  }

  public String getAvocats() {
      return avocats;
  }

  public void setAvocats(String avocats) {
      this.avocats = avocats;
  }

  public String getAbstrats() {
      return abstrats;
  }

  public void setAbstrats(String abstrats) {
      this.abstrats = abstrats;
  }

  public String getResume() {
      return resume;
  }

  public void setResume(String resume) {
      this.resume = resume;
  }

  public Date getDateLecture() {
      return dateLecture;
  }

  public void setDateLecture(Date dateLecture) {
      this.dateLecture = dateLecture;
  }

  public String getCitation() {
      return citation;
  }

  public void setCitation(String citation) {
      this.citation = citation;
  }

  public String getNature() {
    return nature;
  }

  public void setNature(String nature) {
    this.nature = nature;
  }

  public String getOrigine() {
    return origine;
  }

  public void setOrigine(String origine) {
    this.origine = origine;
  }

}
