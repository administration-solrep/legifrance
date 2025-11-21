package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.nature.LODANature;

public enum LawDecreeFacet implements EnumFacet {

  NATURE("nature", "nature"),
  TEXT_NATURE("textTitles.nature", "nature"),
  DATE_SIGNATURE("dateTexte", "dateSignature"),
  TEXT_DATE_SIGNATURE("textTitles.dateTexte", "dateSignature"),
  DATE_PUBLICATION("datePubli", "datePublication"),
  TEXT_DATE_PUBLICATION("textTitles.datePubli", "datePublication"),
  TEXT_LEGAL_STATUS("textTitles.etat", "etatTexte"),
  ARTICLE_LEGAL_STATUS("articles.etat", "etatArticle"),
  NUM_ARTICLE("articles.num", "numArticle"),
  NUM_TEXTE("num", "num"),
  NOR("nor", "nor"),
  ADVANCED_TEXTE_ID("id", "advancedTexteId"),
  DATE_VERSION("dateDebut", "dateVersion"),
  APPELLATION("appellations", "appellation");

  private final String field;
  private final String name;

  private LawDecreeFacet(String field, String name) {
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
      case TEXT_NATURE:
        usedEnum = LODANature.valueOfIgnoreCase(field);
        break;

      default:
        usedEnum = null;
        break;

      }

      return usedEnum;
  }

}
