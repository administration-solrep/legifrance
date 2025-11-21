package fr.gouv.lf.search.fond;

import fr.gouv.lf.search.enums.NestedField;

public class NestedConfiguration {

  private NestedField nestedField;

  public NestedConfiguration(NestedField nestedField) {
      this.nestedField = nestedField;
  }

  public NestedField getNestedField() {
      return nestedField;
  }

}
