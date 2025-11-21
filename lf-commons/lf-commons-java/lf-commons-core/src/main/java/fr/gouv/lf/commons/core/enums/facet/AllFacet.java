package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.Fond;

public enum AllFacet implements EnumFacet {

  FOND("origine", "fonds");

  private final String field;
  private final String name;

  private AllFacet(String field, String name) {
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

      EnumWithValue usedEnum;

      switch (this) {

      case FOND:
        usedEnum = Fond.valueOf(field);
        break;

      default:
        usedEnum = null;
        break;

      }

      return usedEnum;
  }

  public static AllFacet getFacetFromField(String field) {
      AllFacet facetFromField = null;
      for (AllFacet facet : AllFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }

      return facetFromField;
  }

  public static AllFacet getFacetFromName(String name) {
      AllFacet facetFromName = null;
      for (AllFacet facet : AllFacet.values()) {
        if (facet.getName().equals(name)) {
            facetFromName = facet;
        }
      }

      return facetFromName;
  }

}
