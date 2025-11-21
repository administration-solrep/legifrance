package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum Opposabilite implements EnumWithValue {

  O("Circulaires opposables");

  private final String value;

  private Opposabilite(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (Opposabilite enumElem : Opposabilite.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

  public static Opposabilite valueOfIgnoreCase(String strValue) {
      Opposabilite valeur = null;

      if (StringUtils.isNotBlank(strValue)) {
        for (Opposabilite enumValue : Opposabilite.values()) {
            if (strValue.equalsIgnoreCase(enumValue.toString())) {
              valeur = enumValue;
            }
        }
      }
      return valeur;
  }

}
