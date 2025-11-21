package fr.gouv.lf.commons.core.enums;

import fr.gouv.lf.commons.core.EnumWithValue;

import java.util.ArrayList;
import java.util.List;

public enum PlanDeClassement implements EnumWithValue {

  T("Restreindre les résultats aux arrêts présents dans le plan de classement");

  private String value;

  private PlanDeClassement(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (PlanDeClassement enumElem : PlanDeClassement.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

}
