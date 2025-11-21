package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum TypePublicationBulletin implements EnumWithValue {

  T("Décisions publiées au bulletin"),
  F("Décisions non publiées au bulletin");

  private String value;

  private TypePublicationBulletin(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (TypePublicationBulletin enumElem : TypePublicationBulletin.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

}
