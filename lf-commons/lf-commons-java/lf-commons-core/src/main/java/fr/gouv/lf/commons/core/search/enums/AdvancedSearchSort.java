package fr.gouv.lf.commons.core.search.enums;

public enum AdvancedSearchSort {
  PERTINENCE("result.sort.pert"),
  SIGNATURE_DATE_DESC("result.sort.siganteChrono"),
  SIGNATURE_DATE_ASC("result.sort.sigchrono"),
  PUBLICATION_DATE_DESC("result.sort.publianteChrono"),
  PUBLICATION_DATE_ASC("result.sort.publichrono"),
  DATE_DESC("result.sort.dateAntechrono"),
  DATE_ASC("result.sort.dateChrono");

  private String label;

  private AdvancedSearchSort(String label) {
      this.label = label;
  }

  public String getLabel() {
      return label;
  }

}
