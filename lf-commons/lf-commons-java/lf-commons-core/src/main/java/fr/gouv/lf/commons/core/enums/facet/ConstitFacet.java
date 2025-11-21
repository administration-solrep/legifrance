package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

public enum ConstitFacet implements EnumFacet {

  TYPE_DECISION("typeDecision", "typeControle"),
  SOLUTION_CONSTIT("solution", "solutionConstit"),
  NATURE_CONSTIT("natureQualifiee", "natureConstit"),
  NATURE_NORME_AUTRE("natureQualifiee", "natureNormeAutre"),
  NATURE_ELCT("natureQualifiee", "natureElection"),
  SOLUTION_ELECT("solution", "solutionElect"),
  NATURE_AUTRE("natureQualifiee", "natureAutre"),
  SOLUTION_AUTRE("solution", "solutionAutre"),
  DATE_LOI("dateLoiDef", "dateLoi"),
  NUM_LOI("numLoiDef", "numLoi"),
  DATE_DECISION("dateTexte", "dateDecision"),
  TITRE("titre", "titre"),
  TITRE_DEFEREE("titreLoiDef", "titreLoi"),
  NOR("nor", "nor"),
  NUMERO_DECISION("num", "numDecision");

  private final String field;
  private final String name;

  private ConstitFacet(String field, String name) {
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

  public static ConstitFacet getFacetFromField(String field) {
      ConstitFacet facetFromField = null;
      for (ConstitFacet facet : ConstitFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }

      return facetFromField;
  }

  public static ConstitFacet getFacetFromName(String name) {
      ConstitFacet facetFromName = null;
      for (ConstitFacet facet : ConstitFacet.values()) {
        if (facet.getName().equals(name)) {
            facetFromName = facet;
        }
      }

      return facetFromName;
  }

}
