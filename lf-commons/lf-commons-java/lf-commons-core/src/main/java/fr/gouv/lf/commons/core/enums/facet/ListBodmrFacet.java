package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

public enum ListBodmrFacet implements EnumFacet {

  YEARS("texts.dateBodmr", "facetteYearPubli");

  private final String field;
  private final String name;

  private ListBodmrFacet(String field, String name) {
    this.field = field;
    this.name = name;
  }

  public String getField() {
    return field;
  }

  public String getName() {
    return name;
  }

  @Override
  public EnumWithValue getEnumFromData(String field) {

    return null;
  }

}
