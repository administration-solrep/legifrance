package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PlanDeClassement;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;

public enum CetatFacet implements EnumFacet {

  JURIDICTION_NATURE("natureJuridiction", "juridiction"),
  PUBLICATION_RECUEIL("publicationRecueil", "publiRecueil"),
  DATE_DECISION("dateTexte", "dateDecision"),
  DATE_VERSEMENT("dateVersement", "dateVersement"),
  NUMERO_DECISION("num.search", "numDecision"),
  ECLI("ecli.search", "ecli"),
  PDC_SEARCH_IN_ARBRO("libelleArbo", "pdcSearchArbo"),
  PDC_SEARCH_IN_ARBRO_BY_ID("arbo", "pdcSearchArboId"),
  PDC_CHECKBOX_RESTREINDRE_ARRET("restreindreArretPlanClassement", "pdcRestreindreArret"),
  PLAN_DE_CLASSEMENT("planClassement", "planClassement");

  private final String field;
  private final String name;

  private CetatFacet(String field, String name) {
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

      case JURIDICTION_NATURE:
        usedEnum = Juridictions.valueOf(field);
        break;
      case PUBLICATION_RECUEIL:
        usedEnum = PublicationRecueil.valueOf(field);
        break;
      case PDC_CHECKBOX_RESTREINDRE_ARRET:
        usedEnum = PlanDeClassement.valueOf(field);
        break;

      default:
        usedEnum = null;
        break;

      }

      return usedEnum;
  }

  public static CetatFacet getFacetFromField(String field) {
      CetatFacet facetFromField = null;
      for (CetatFacet facet : CetatFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }

      return facetFromField;
  }

}
