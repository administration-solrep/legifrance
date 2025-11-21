package fr.gouv.lf.commons.core.enums;

public enum DepartmentBocc {
  TRA("Ministère chargé de l’agriculture"),
  AGR("Ministère chargé du travail");

  private String label;

  private DepartmentBocc(String label) {
    this.label = label;
  }

  public String getLabel() {
    return label;
  }

  public static boolean hasLabel(String label) {
    for (DepartmentBocc departmentBocc : DepartmentBocc.values()) {
      if (departmentBocc.getLabel().equals(label)) {
        return true;
      }
    }
    return false;
  }

  public static DepartmentBocc fromString(String value) {
    for (DepartmentBocc departmentBocc : DepartmentBocc.values()) {
      if (departmentBocc.getLabel().equals(value)) {
        return departmentBocc;
      }
    }
    return null;
  }


}
