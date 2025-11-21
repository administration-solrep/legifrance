package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

public enum CodeFacet implements EnumFacet {

  NOM_CODE("titreLong", "nomCode"),
  CODE_TITLE("titreLong", "codeTitle"),
  TEXT_NOM_CODE("textTitles.titreLong", "nomCode"),
  NUM_ARTICLE("articles.num", "numArticle"),
  DATE_VERSION("dateDebut", "dateVersion"),
  TEXT_LEGAL_STATUS("textTitles.etat", "etatTexte"),
  ARTICLE_LEGAL_STATUS("articles.etat", "etatArticle");

  private final String field;
  private final String name;

  private CodeFacet(String field, String name) {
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
