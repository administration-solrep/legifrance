package fr.gouv.lf.commons.core.enums.nature;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum ConstitAutreNature implements EnumWithValue {
  AVIS("Avis sur circonstances exceptionnelles"),
  DECHEANCE("Déchéance parlementaire"),
  INCOMPAT("Incompatibilité"),
  ORGA("Décision d’organisation interne"),
  OF("Obligations fiscales");

  private final String value;

  private ConstitAutreNature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static String getValueFromString(String strEnum) {
      String value = strEnum;
      for (ConstitAutreNature nature : ConstitAutreNature.values()) {
        if (nature.toString().equals(strEnum)) {
            value = nature.getValue();
        }
      }

      return value;
  }

  public static ConstitAutreNature getEnumFromString(String strEnum) {
      ConstitAutreNature foundNature = null;
      for (ConstitAutreNature nature : ConstitAutreNature.values()) {
        if (nature.toString().equals(strEnum)) {
            foundNature = nature;
        }
      }

      return foundNature;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (ConstitAutreNature enumElem : ConstitAutreNature.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
