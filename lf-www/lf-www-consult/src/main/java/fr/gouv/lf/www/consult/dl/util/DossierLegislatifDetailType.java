package fr.gouv.lf.www.consult.dl.util;

public enum DossierLegislatifDetailType {

  CONTENU("Contenu"),
  EXPOSE_MOTIFS("Exposé des motifs"),
  ECHEANCIER("Échéancier");

  private final String value;

  private DossierLegislatifDetailType(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

}
