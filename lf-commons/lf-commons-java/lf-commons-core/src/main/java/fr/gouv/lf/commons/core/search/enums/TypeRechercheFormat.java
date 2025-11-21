package fr.gouv.lf.commons.core.search.enums;

public enum TypeRechercheFormat {
  DATE("date"),
  ETAT("etat"),
  ALL("all")
  ;

  private String type;

  public String getType() {
      return type;
  }

  private TypeRechercheFormat(String type) {
      this.type = type;
  }
}
