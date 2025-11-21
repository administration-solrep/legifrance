package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.Formation;
import fr.gouv.lf.commons.core.enums.NatureDecision;
import fr.gouv.lf.commons.core.enums.PlanDeClassement;
import fr.gouv.lf.commons.core.enums.TypePublicationBulletin;

public enum JuriFacet implements EnumFacet {

  NIVEAU_JURIDICTION("", "niveau"),
  DATE_DECISION("dateTexte", "dateDecision"),
  NUM_BULLETIN("numeroPublicationBulletin", "numeroBulletin"),
  ANNEE_BULLETIN("annePublicationBulletin", "anneeBulletin"),
  CASSATION_TYPE_PUBLICATION_BULLETIN("typePublicationBulletin", "cassPubliBulletin"),
  CASSATION_ANNEE_PUBLICATION_BULLETIN("annePublicationBulletin", "cassAnneeBulletin"),
  CASSATION_NUMERO_PUBLICATION_BULLETIN("numeroPublicationBulletin", "cassNumBulletin"),
  CASSATION_NATURE_DECISION("nature", "cassDecision"),
  CASSATION_FORMATION("formation", "cassFormation"),
  CASSATION_DECISION_ATTAQUEE("decisionAttaquee.formation.search", "cassDecisionAttaquee"),
  APPEL_SIEGE_APPEL("siegeAppel", "siegeAppel"),
  PREMIER_DEGRE_TYPE_JURIDICTION("natureJuridiction", "premiereJuri"),
  JURIDICTION_JUDICIAIRE("juridictionJudiciaire", "juridictionJudiciaire"),
  ECLI("ecli", "ecli"),
  NUM_AFFAIRE("numeroAffaire", "numAffaire"),
  LIEU_DECISION("decisionAttaquee.formation.search", "lieuDecision"),
  DATE_DECISION_ATTAQUEE("decisionAttaquee.date", "dateDecisionAttaquee"),
  PREMIER_DEGRE_SIEGE("titre", "siegePremierDegre"),
  PDC_SEARCH_IN_ARBRO("libelleArbo", "pdcSearchArbo"),
  PDC_SEARCH_IN_ARBRO_BY_ID("arbo", "pdcSearchArboId"),
  PDC_CHECKBOX_RESTREINDRE_ARRET("restreindreArretPlanClassement", "pdcRestreindreArret"),
  PLAN_DE_CLASSEMENT("planClassement", "planClassement");

  private final String field;
  private final String name;

  private JuriFacet(String field, String name) {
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
      case CASSATION_NATURE_DECISION:
        usedEnum = NatureDecision.valueOf(field.toUpperCase());
        break;
      case CASSATION_FORMATION:
        usedEnum = Formation.valueOf(field);
        break;
      case CASSATION_TYPE_PUBLICATION_BULLETIN:
        usedEnum = TypePublicationBulletin.valueOf(field);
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

  public static JuriFacet getFacetFromField(String field) {
      JuriFacet facetFromField = null;
      for (JuriFacet facet : JuriFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }
      return facetFromField;
  }

}
