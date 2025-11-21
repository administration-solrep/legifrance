package fr.gouv.lf.commons.impl.model.accord;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant une adresse postale")
public class AdressePostale {

  @Schema(description="Code postal", example="75005")
  private String codePostal;

  @Schema(description="Ville", example="PARIS")
  private String ville;

  public String getCodePostal() {
      return codePostal;
  }

  public void setCodePostal(String codePostal) {
      this.codePostal = codePostal;
  }

  public String getVille() {
      return ville;
  }

  public void setVille(String ville) {
      this.ville = ville;
  }

}
