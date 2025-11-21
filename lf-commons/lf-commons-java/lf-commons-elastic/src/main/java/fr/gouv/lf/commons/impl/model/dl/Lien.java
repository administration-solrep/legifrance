package fr.gouv.lf.commons.impl.model.dl;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un lien dans l'arborescence d'un dossier législatif")
public class Lien {

  @Schema(description="Identifiant du lien",example="1415810924079")
  private String id;

  @Schema(description="Libellé",example="Dossier législatif du Sénat")
  private String libelle;

  @Schema(description="Lien vers le dossier législatif",example="http://www.senat.fr/dossier-legislatif/pjl14-096.html")
  private String lien;

  @Schema(description="Texte associé")
  private String data;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getLibelle() {
      return libelle;
  }

  public void setLibelle(String libelle) {
      this.libelle = libelle;
  }

  public String getLien() {
      return lien;
  }

  public void setLien(String lien) {
      this.lien = lien;
  }

  public String getData() {
      return data;
  }

  public void setData(String data) {
      this.data = data;
  }

}
