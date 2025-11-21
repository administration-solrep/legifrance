package fr.gouv.lf.commons.impl.model.dl;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un dossier pour les dossiers legislatifs")
public class Dossier {

  @Schema(description="Identifiant")
  private String idTexte;

  @Schema(example="Projet de loi",description="Libellé")
  private String libelleTexte;

  @Schema(description="Contenu html du dossier")
  private String contenuDossier;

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

  public String getContenuDossier() {
      return contenuDossier;
  }

  public void setContenuDossier(String contenuDossier) {
      this.contenuDossier = contenuDossier;
  }

}
