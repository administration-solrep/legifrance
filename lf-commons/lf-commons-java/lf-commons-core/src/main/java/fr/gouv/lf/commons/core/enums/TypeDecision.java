package fr.gouv.lf.commons.core.enums;

public enum TypeDecision {
  NORME("Contrôle des normes", "normes"),
  CONTENTIEUX_ELECT("Contentieux électoral", "elect"),
  AUTRE("Autres décisions", "autre");

  private String label;
  private String ihmValue;

  private TypeDecision(String label, String value) {
      this.label = label;
      this.ihmValue = value;
  }

  public String getLabel() {
      return label;
  }

  public String getIhmValue() {
      return ihmValue;
  }

}
