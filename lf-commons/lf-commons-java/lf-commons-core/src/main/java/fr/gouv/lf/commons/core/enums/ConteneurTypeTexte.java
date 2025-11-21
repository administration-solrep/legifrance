package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * Cette énum est définit dans l'ordre de priorité d'intérêt au sens CURRENT des état_juridique
 *
 * @author user
 *
 */
public enum ConteneurTypeTexte implements EnumWithValue {
  TEXTE_ATTACHE("Textes Attachés"),
  TEXTE_BASE("Texte de base"),
  TEXTE_SALAIRE("Textes Salaires"),
  TEXTE_EXTENSION("Textes Extensions");

  private final String value;

  private ConteneurTypeTexte(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static ConteneurTypeTexte getEnumFromValue(String searchString) {
      for (ConteneurTypeTexte v : values()) {
        if (v.getValue().equals(searchString)) {
            return v;
        }
      }
      return null;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (ConteneurTypeTexte enumElem : ConteneurTypeTexte.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
