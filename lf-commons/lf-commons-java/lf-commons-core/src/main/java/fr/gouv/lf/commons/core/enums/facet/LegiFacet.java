package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.EtatJuridique;

public enum LegiFacet implements EnumFacet {

  TEXT_LEGAL_STATUS("textTitles.etat", "etatTexte"),
  LEGAL_STATUS("etat", "facetteEtat"),
  ARTICLE_LEGAL_STATUS("articles.etat", "etatArticle"),
  DATE_VERSION("textTitles.dateEtat", "facetteDateVersion");

  private final String field;
  private final String name;

  private LegiFacet(String field, String name) {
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

      case TEXT_LEGAL_STATUS:
      case ARTICLE_LEGAL_STATUS:
        usedEnum = EtatJuridique.valueOf(field);
        break;

      default:
        usedEnum = null;
        break;

      }

      return usedEnum;
  }

  public static LegiFacet getFacetFromField(String field) {
      LegiFacet facetFromField = null;
      for (LegiFacet facet : LegiFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }

      return facetFromField;
  }

}
