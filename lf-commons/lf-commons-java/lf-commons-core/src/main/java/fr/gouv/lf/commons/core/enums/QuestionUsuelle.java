package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum QuestionUsuelle implements EnumWithValue {

  CHAMP_APPLICATION("Champ d'application"),
  DUREE("Durée du congé payé"),
  CONGES_EXCEPTIONNELS("Congés exceptionnels"),
  SALAIRES("Salaire"),
  PERIODE_ESSAI("Période d’essai"),
  PREAVIS("Préavis de rupture du contrat de travail"),
  INDEMNITES_LICENCIEMENT("Indemnités de licenciement");

  private final String value;

  private QuestionUsuelle(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {

      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (QuestionUsuelle enumElem : QuestionUsuelle.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
