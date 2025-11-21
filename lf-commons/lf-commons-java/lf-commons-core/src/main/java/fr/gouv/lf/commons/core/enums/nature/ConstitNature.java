package fr.gouv.lf.commons.core.enums.nature;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum ConstitNature implements EnumWithValue {

  TRAITE("Traité (DC)"),
  RGLMT_ASSEMBLEE("Règlements des Assemblées (DC)"),
  LOI_ORGA("Loi organique (DC)"),
  LOI_ORDI("Loi ordinaire (DC)"),
  DISPOSITION("Dispositions promulguées (QPC)"),
  LOI_PAYS("Loi du pays (LP)"),
  COMP_OUTRE_MER("Compétences outre-mer (LOM)"),
  REF_INI_PAR("Referendum d'initiative partagée (RIP)");


  private final String value;

  private ConstitNature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static String getValueFromString(String strEnum) {
      String value = strEnum;
      for (ConstitNature nature : ConstitNature.values()) {
        if (nature.toString().equals(strEnum)) {
            value = nature.getValue();
        }
      }

      return value;
  }

  public static ConstitNature getEnumFromString(String strEnum) {
      ConstitNature foundNature = null;
      for (ConstitNature nature : ConstitNature.values()) {
        if (nature.toString().equals(strEnum)) {
            foundNature = nature;
        }
      }

      return foundNature;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (ConstitNature enumElem : ConstitNature.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
