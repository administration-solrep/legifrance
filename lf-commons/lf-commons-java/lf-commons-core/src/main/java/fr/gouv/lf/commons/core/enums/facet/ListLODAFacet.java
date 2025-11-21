package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.nature.LODANature;

public enum ListLODAFacet implements EnumFacet {

  NATURE("nature", "facetteNature"),
  LEGAL_STATUS("etat", "facetteEtat"),
  DATE_SIGNATURE("dateTexte", "facetteDateSignature"),
  DATE_PUBLICATION("datePubli", "facetteDatePubli");

  private final String field;
  private final String name;

  private ListLODAFacet(String field, String name) {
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

      case NATURE:
        usedEnum = LODANature.valueOfIgnoreCase(field);
        break;

      default:
        usedEnum = null;
        break;

      }

      return usedEnum;
  }

}
