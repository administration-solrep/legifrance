package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.QuestionUsuelle;
import fr.gouv.lf.commons.core.enums.TextesBase;

public enum KaliFacet implements EnumFacet {

  ACTIVITE("activitePro", "activite"),
  ARTICLE_LEGAL_STATUS("articlesEtat", "etatArticle"),
  ARTICLE_NUMERO("articlesNum.search", "numArticle"),
  ARTICLE_QUESTION_USUELLE("articlesCalipsos", "questionUsuelle"),
  CODE_NAF_OU_APE("codesNomenclatures", "codeNaf"),
  DATE_SIGNATURE("dateTexte", "dateSignature"),
  DATE_PUBLICATION("datePubli", "datePubli"),
  IDCC("conteneurs.numero", "idcc"),
  IDCONTENEUR("conteneurs.cid", "cidKaliCont"),
  LEGAL_STATUS("etat", "etatTexte"),
  NOR("nor", "nor"),
  ADVANCED_TEXTE_ID("id", "advancedTexteId"),
  NUMERO_BO("numeroBo", "numBo"),
  NUM_TEXTE_CITE("articlesTexteCitationNum", "numTexteCite"),
  NATURE_TEXTE_CITE("articlesTexteCitationNature", "natureTexteCite"),
  DATE_PUBLI_TEXTE_CITE("articlesTexteCitationDatePubli", "datePubliTexteCite"),
  NOM_CODE_CITE("articlesCitationTitre", "nomCodeCite"),
  NUM_ARTICLE_CODE_CITE("articlesCodeCitationArticleNum", "numArticleCite"),
  TEXTE_BASE("typeTexte", "texteBase");

  private final String field;
  private final String name;

  private KaliFacet(String field, String name) {
      this.field = field;
      this.name = name;
  }

  @Override
  public String getField() {
      return field;
  }

  @Override
  public String getName() {
      return name;
  }

  @Override
  public EnumWithValue getEnumFromData(String field) {
      EnumWithValue usedEnum;

      switch (this) {

      case LEGAL_STATUS:
      case ARTICLE_LEGAL_STATUS:
        usedEnum = EtatJuridique.valueOf(field);
        break;

      case ARTICLE_QUESTION_USUELLE:
        usedEnum = QuestionUsuelle.valueOf(field);
        break;

      case TEXTE_BASE:
        usedEnum = TextesBase.valueOfIgnoreCase(field);
        break;

      default:
        usedEnum = null;
        break;

      }

      return usedEnum;
  }

  public static KaliFacet getFacetFromName(String name) {
      KaliFacet facetFromName = null;
      for (KaliFacet facet : KaliFacet.values()) {
        if (facet.getName().equals(name)) {
            facetFromName = facet;
        }
      }
      return facetFromName;
  }
}
