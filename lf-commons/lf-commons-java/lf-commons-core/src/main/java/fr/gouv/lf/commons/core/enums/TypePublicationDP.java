package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum TypePublicationDP implements EnumWithValue {
  O("Type de publication");

  private final String value;

  private TypePublicationDP(String value) {
    this.value = value;
  }

  @Override
  public String getValue() {
    return this.value;
  }

  @Override
  public List<String> getAllValues() {
    List<String> allValues = new ArrayList<>();
    for(TypePublicationDP element : TypePublicationDP.values()) {
      allValues.add(element.getValue());
    }
    return allValues;
  }

}
