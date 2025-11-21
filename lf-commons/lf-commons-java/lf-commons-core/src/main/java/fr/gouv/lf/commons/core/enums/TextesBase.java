package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum TextesBase implements EnumWithValue {

  TEXTE_BASE("Textes de base");

  private final String value;

  private TextesBase(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (TextesBase enumElem : TextesBase.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

  public static TextesBase valueOfIgnoreCase(String strValue) {
      TextesBase valeur = null;

      if (StringUtils.isNotBlank(strValue)) {
        for (TextesBase enumValue : TextesBase.values()) {
            if (strValue.equalsIgnoreCase(enumValue.toString())) {
              valeur = enumValue;
            }
        }
      }
      return valeur;
  }

}
