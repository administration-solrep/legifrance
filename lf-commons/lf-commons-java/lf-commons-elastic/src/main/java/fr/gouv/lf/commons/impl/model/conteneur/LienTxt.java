package fr.gouv.lf.commons.impl.model.conteneur;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant un lien vers un texte")
public class LienTxt {

  @Schema(description="Identifiant du texte")
  private String id;

  @Schema(description="Titre")
  private String titre;

  @Schema(description="Numéro de séquence")
  private Long numSequence;

  @Schema(description="Numéro d'ordre")
  private Long ordre;

  @Schema(description="Ministère lié au texte")
  private String ministere;

  @Schema(description="Nature")
  private String nature;

  @Schema(description="Autorité lié au texte")
  private String autorite;

  @Schema(description="Émetteur")
  private String emetteur;

  @Schema(description="Etat juridique du texte")
  private String etat;

  @Schema(description="Dernière date de modification du texte")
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
