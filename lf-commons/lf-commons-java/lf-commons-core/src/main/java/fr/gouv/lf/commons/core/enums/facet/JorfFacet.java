package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.nature.JoNature;

public enum JorfFacet implements EnumFacet {

  NATURE("nature", "nature"),
  DATE_SIGNATURE("dateTexte", "dateSignature"),
  DATE_PUBLICATION("datePubli", "datePublication"),
  EMETTEUR("emetteur", "emetteur"),
  AUTORITE("autorite", "autorite"),
  DECORATION("aggregateSearchField", "decoration"),
  DELEGATION("titreLong", "delegation"),
  NUM_ARTICLE("articles.num", "numArticle"),
  NUM_TEXTE("num", "num"),
  NOR("nor", "nor"),
  ADVANCED_TEXTE_ID("id", "advancedTexteId"),
  ARTICLE_LEGAL_STATUS("articles.etat", "etatArticle"),
  MINISTERE("ministere", "ministere"),
  APPELLATION("appellations", "appellation");

  private final String field;
  private final String name;

  private JorfFacet(String field, String name) {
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
            usedEnum = JoNature.valueOfIgnoreCase(field);
            break;
        default:
            usedEnum = null;
            break;
      }

      return usedEnum;
  }

  public static JorfFacet getFacetFromField(String field) {
      JorfFacet facetFromField = null;
      for (JorfFacet facet : JorfFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }

      return facetFromField;
  }

}
