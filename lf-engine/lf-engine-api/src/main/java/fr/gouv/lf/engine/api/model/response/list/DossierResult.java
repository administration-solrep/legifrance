package fr.gouv.lf.engine.api.model.response.list;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un dossier")
public class DossierResult {

  @Schema(description="Identifiant du texte", example="JORFTEXT000037882341")
  private String idTexte;

  @Schema(description="Titre du texte", example="LOI n° 2018-1317 du 28 décembre 2018 de finances pour 2019")
  private String libelleTexte;

  public String getIdTexte() {
      return idTexte;
  }

  public void setIdTexte(String idTexte) {
      this.idTexte = idTexte;
  }

  public String getLibelleTexte() {
      return libelleTexte;
  }

  public void setLibelleTexte(String libelleTexte) {
      this.libelleTexte = libelleTexte;
  }

}
