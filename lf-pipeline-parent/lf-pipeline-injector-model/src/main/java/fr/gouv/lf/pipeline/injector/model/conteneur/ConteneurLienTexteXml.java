package fr.gouv.lf.pipeline.injector.model.conteneur;

import java.util.Date;

public class ConteneurLienTexteXml {

  private String id;
  private String titre;
  private Long ordre;
  private Long numSequence;
  private String ministere;
  private String nature;
  private String autorite;
  private String emetteur;
  private String etat;
  private Date dateModif;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public Long getOrdre() {
      return ordre;
  }

  public void setOrdre(Long ordre) {
      this.ordre = ordre;
  }

  public String getMinistere() {
      return ministere;
  }

  public void setMinistere(String ministere) {
      this.ministere = ministere;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getAutorite() {
      return autorite;
  }

  public void setAutorite(String autorite) {
      this.autorite = autorite;
  }

  public String getEmetteur() {
      return emetteur;
  }

  public void setEmetteur(String emetteur) {
      this.emetteur = emetteur;
  }

  public Long getNumSequence() {
      return numSequence;
  }

  public void setNumSequence(Long numSequence) {
      this.numSequence = numSequence;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public Date getDateModif() {
      return dateModif;
  }

  public void setDateModif(Date dateModif) {
      this.dateModif = dateModif;
  }

}
