package fr.gouv.lf.commons.core.enums;

/**
 * Enumeration utilisee pour le fond "Questions Ecrites Parlementaires".
 *
 * @author Sopra-Steria.
 */
public enum TypeAssemblee {
  AN("Assemblée nationale"),
  SENAT("Sénat");

  private String value;

  private TypeAssemblee(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

}
