package fr.gouv.lf.commons.core.enums.nature;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum CetatNature implements EnumWithValue {

  DECISION("Décisions"),
  CONTENTIEUX("Avis contentieux"),
  ORDONNANCE("Ordonnance"),
  ARRET("Arrêts"),
  JUGEMENT("Jugements");

  private final String value;

  private CetatNature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (CetatNature enumElem : CetatNature.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
