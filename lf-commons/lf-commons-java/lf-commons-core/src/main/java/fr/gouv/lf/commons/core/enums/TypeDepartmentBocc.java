package fr.gouv.lf.commons.core.enums;

/**
 * Enumeration utilisee pour liste des types de ministeres emetteurs
 * utilises par les BOCC.
 *
 * @author Sopra-Steria.
 *
 */
public enum TypeDepartmentBocc {

  TRA("Ministère chargé du travail"),
  AGR("Ministère chargé de l’agriculture");

  private TypeDepartmentBocc(String label) {
    this.label = label;
  }

  private String label;

  public String getLabel() {
    return label;
  }



}
