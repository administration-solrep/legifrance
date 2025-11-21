package fr.gouv.lf.commons.impl.model.accord;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un syndicat")
public class Syndicat {

  @Schema(description="Code", example="3")
  private String code;

  @Schema(description="Libellé", example="CFDT")
  private String libelle;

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

}
