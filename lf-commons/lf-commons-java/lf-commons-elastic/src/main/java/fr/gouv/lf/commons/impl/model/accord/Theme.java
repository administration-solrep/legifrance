package fr.gouv.lf.commons.impl.model.accord;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un thème")
public class Theme {

  @Schema(description="Code", example="123")
  private String code;

  @Schema(description="Libellé", example="Calendrier des négociations")
  private String libelle;

  @Schema(description="Groupe", example="10")
  private String groupe;

  public String getCode() {
      return code;
  }

  public void setCode(String code) {
      this.code = code;
  }

  public String getLibelle() {
      return libelle;
  }

  public void setLibelle(String libelle) {
      this.libelle = libelle;
  }

  public String getGroupe() {
      return groupe;
  }

  public void setGroupe(String groupe) {
      this.groupe = groupe;
  }

}
