package fr.gouv.lf.commons.core.enums;

public enum DossierLegislatifCategorie {

  TEXTES_PUBLIES("Textes publiés"),
  TEXTES_EN_PREPARATION("Textes en préparation");

  private final String libelle;

  private DossierLegislatifCategorie(String libelle) {
      this.libelle = libelle;
  }

  public String getLibelle() {
      return libelle;
  }

}
