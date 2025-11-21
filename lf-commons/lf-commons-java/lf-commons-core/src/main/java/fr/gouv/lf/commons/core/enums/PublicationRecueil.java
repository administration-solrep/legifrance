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
public enum PublicationRecueil implements EnumWithValue {
  PUBLIE("Décisions figurant au recueil"),
  NON_PUBLIE("Décisions ne figurant pas au recueil");

  private final String value;

  private PublicationRecueil(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static PublicationRecueil getEnumFromString(String strEtat) {

      if (strEtat != null && !strEtat.isEmpty()) {
        try {
            return PublicationRecueil.valueOf(strEtat);
        } catch (Exception e) {
            return NON_PUBLIE;
        }
      }
      return NON_PUBLIE;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (PublicationRecueil enumElem : PublicationRecueil.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
