package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum NatureDecision implements EnumWithValue {

  ARRET("Arrêt"),
  AVIS("Avis"),
  ORDONNANCE("Ordonnance");

  private final String value;

  private NatureDecision(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }


  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (NatureDecision enumElem : NatureDecision.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
