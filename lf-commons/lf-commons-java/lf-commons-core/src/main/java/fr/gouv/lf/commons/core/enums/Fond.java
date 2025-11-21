package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum Fond implements EnumWithValue {
  CODE("Codes"),
  LEGI("Textes consolidés"),
  JORF("Journal officiel"),
  CIRC("Circulaires et instructions"),
  CONSTIT("Jurisprudence constitutionnelle"),
  CETAT("Jurisprudence administrative"),
  JURI("Jurisprudence judiciaire"),
  KALI("Accords de branche et conventions collectives"),
  ACCO("Accords d'entreprise"),
  CNIL("CNIL"),
  JUFI("Jurisprudence financière");

  private final String value;

  private Fond(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static String getValueFromString(String strEnum) {
      String value = strEnum;
      for (Fond elem : Fond.values()) {
        if (elem.toString().equals(strEnum)) {
            value = elem.getValue();
        }
      }

      return value;
  }

  public static Fond getEnumFromString(String strEnum) {
      Fond found = null;
      for (Fond nature : Fond.values()) {
        if (nature.toString().equals(strEnum)) {
            found = nature;
        }
      }

      return found;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (Fond enumElem : Fond.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

  public static String getRootElement(String fileName) {
    for (Fond fund : Fond.values()) {
      if (fileName.contains(fund.toString())) {
        return fund.toString();
      }
    }
    return null;
  }

}
