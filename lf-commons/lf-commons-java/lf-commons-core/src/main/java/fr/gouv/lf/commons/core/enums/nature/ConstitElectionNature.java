package fr.gouv.lf.commons.core.enums.nature;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum ConstitElectionNature implements EnumWithValue {
  AN("Election à l’Assemblée Nationale"),
  PDR("Election du Président de la République"),
  REF("Référendum"),
  SEN("Election du Sénat"),
  ELEC("Autres décisions du contentieux électoral");

  private final String value;

  private ConstitElectionNature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static String getValueFromString(String strEnum) {
      String value = strEnum;
      for (ConstitElectionNature nature : ConstitElectionNature.values()) {
        if (nature.toString().equals(strEnum)) {
            value = nature.getValue();
        }
      }

      return value;
  }

  public static ConstitElectionNature getEnumFromString(String strEnum) {
      ConstitElectionNature foundNature = null;
      for (ConstitElectionNature nature : ConstitElectionNature.values()) {
        if (nature.toString().equals(strEnum)) {
            foundNature = nature;
        }
      }

      return foundNature;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (ConstitElectionNature enumElem : ConstitElectionNature.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
