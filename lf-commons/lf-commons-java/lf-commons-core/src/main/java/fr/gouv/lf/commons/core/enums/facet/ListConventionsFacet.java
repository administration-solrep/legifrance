package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

public enum ListConventionsFacet implements EnumFacet {

  LEGAL_STATUS("etat", "facetteEtat"),
  MOTS_CLES("motsCles", "facetteMotsCles"),
  CODE_NAF("codesNomenclatures", "facetteCodeNaf"),
  TEXTE_BASE("typeTexte", "facetteTexteBase");
  private final String field;
  private final String name;

  private ListConventionsFacet(String field, String name) {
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
