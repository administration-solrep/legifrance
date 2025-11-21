package fr.gouv.lf.www.consult.juri.dto;

import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * DTO utilise pour le transport de l'information a destination de la vue d'un
 * texte provenant du fonds JUFI.
 *
 * @author Sopra-Steria.
 */
public class TextJufiDTO extends TextDTO {
  private String juridiction;
  private String formation;
  private String publication;
  private String president;
  private String rapporteur;
  private String commissaire;
  private String avocats;
  private String descripteurs;
  private String resume;
  private Date dateLecture;
  private String citation;
  private String demandeur;
  private String nature;
  private String origine;

  public String getLabelOfPublication() {
    if(StringUtils.isNotEmpty(this.publication)) {
      return "C".equalsIgnoreCase(this.publication) ? "Non publication au recueil" : "Publication au recueil";
    }
    return StringUtils.EMPTY;
  }

  public boolean hasDescripteurs() {
    return StringUtils.isNotEmpty(this.descripteurs);
  }

  public boolean hasResume() {
    return StringUtils.isNotEmpty(this.resume);
  }

  public boolean hasCitation() {
    return StringUtils.isNotEmpty(this.citation);
  }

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
    return publication;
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

  public String getDescripteurs() {
    return descripteurs;
  }

  public void setDescripteurs(String descripteurs) {
    this.descripteurs = descripteurs;
  }

  public String getDemandeur() {
    return demandeur;
  }

  public void setDemandeur(String demandeur) {
    this.demandeur = demandeur;
  }

  @Override
  public String toString() {
    return "TextJufiDTO [juridiction=" + juridiction + ", formation=" + formation + ", publication=" + publication
        + ", president=" + president + ", rapporteur=" + rapporteur + ", commissaire=" + commissaire
        + ", avocats=" + avocats + ", descripteurs=" + descripteurs + ", resume=" + resume + ", dateLecture="
        + dateLecture + ", citation=" + citation + ", demandeur=" + demandeur + "]";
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
