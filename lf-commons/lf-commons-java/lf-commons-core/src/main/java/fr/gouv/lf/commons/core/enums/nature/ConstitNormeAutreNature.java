package fr.gouv.lf.commons.core.enums.nature;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum ConstitNormeAutreNature implements EnumWithValue {
  DELEGALISATION("Délégalisation (L)"),
  FNR("Fin de non recevoir (FNR)");

  private final String value;

  private ConstitNormeAutreNature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static String getValueFromString(String strEnum) {
      String value = strEnum;
      for (ConstitNormeAutreNature nature : ConstitNormeAutreNature.values()) {
        if (nature.toString().equals(strEnum)) {
            value = nature.getValue();
        }
      }

      return value;
  }

  public static ConstitNormeAutreNature getEnumFromString(String strEnum) {
      ConstitNormeAutreNature foundNature = null;
      for (ConstitNormeAutreNature nature : ConstitNormeAutreNature.values()) {
        if (nature.toString().equals(strEnum)) {
            foundNature = nature;
        }
      }

      return foundNature;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (ConstitNormeAutreNature enumElem : ConstitNormeAutreNature.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

}
