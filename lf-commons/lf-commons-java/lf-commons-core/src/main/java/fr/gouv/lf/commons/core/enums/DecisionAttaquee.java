package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum DecisionAttaquee implements EnumWithValue {

  COMMISSION_INDEMNISATION_VICTIMES_INFRACTIONS("Commission d'indemnisation des victimes d’infractions"),
  CONSEIL_PRUDHOMME("Conseil de prud'hommes"),
  COUR_APPEL("Cour d'appel"),
  COUR_ASSISES("Cour d'assises"),
  COUR_CASSATION("Cour de cassation"),
  COUR_JUSTICE_REPUBLIQUE("Cour de justice de la république"),
  COUR_NATIONAL_INCAPACITE_TARIFICATION("Cour nationale de l’incapacité et de la tarification"),
  TRIBUNAL_CORRECTIONNEL("Tribunal correctionnel"),
  TRIBUNAL_COMMERCE("Tribunal de commerce"),
  TRIBUNAL_GRANDE_INSTANCE("Tribunal de grande instance"),
  TRIBUNAL_POLICE("Tribunal de police"),
  TRIBUNAL_PREMIERE_INSTANCE("Tribunal de première instance"),
  TRIBUNAL_AFFAIRES_SECURITE_SOCIALE("Tribunal des affaires de sécurité sociale"),
  TRIBUNAL_FORCES_ARMEES("Tribunal des forces armées"),
  TRIBUNAL_INSTANCE("Tribunal d'instance"),
  TRIBUNAL_CONTENTIEUX_INCAPACITE("Tribunal du contentieux de l'incapacité"),
  TRIBUNAL_MARITIME_COMMERCIAL("Tribunal maritime commercial"),
  TRIBUNAL_PARITAIRE_BAUX_RURAUX("Tribunal paritaire des baux ruraux"),
  TRIBUNAL_SUPERIEURS_APPEL("Tribunal supérieur d'appel");

  private String value;

  private DecisionAttaquee(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (DecisionAttaquee enumElem : DecisionAttaquee.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
