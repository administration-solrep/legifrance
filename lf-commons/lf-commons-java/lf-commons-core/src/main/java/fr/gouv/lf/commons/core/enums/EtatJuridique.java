package fr.gouv.lf.commons.core.enums;

import com.google.common.base.Strings;
import fr.gouv.lf.commons.core.EnumWithValue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Cette énum est définit dans l'ordre de priorité d'intérêt au sens CURRENT des état_juridique
 *
 * @author user
 *
 */
public enum EtatJuridique implements EnumWithValue {
  VIGUEUR("Vigueur", "", "en vigueur "),
  ABROGE_DIFF("Vigueur avec terme", "Abrogé", "en vigueur jusqu'"),
  VIGUEUR_DIFF("Vigueur différée", "", "à venir "),
  VIGUEUR_ETEN("Vigueur - Étendu", "", "en vigueur étendu"),
  VIGUEUR_NON_ETEN("Vigueur - Non Étendu", "", "en vigueur non étendu"),
  ABROGE("Abrogé", "Abrogé", "abrogée ", "abrogé "),
  PERIME("Périmé", "Périmé", "périmée ", "périmé "),
  ANNULE("Annulé", "Annulé", "annulée ", "annulé "),
  MODIFIE("Modifié", "Modifié", "modifiée ", "modifié "),
  DISJOINT("Disjoint", "Disjoint", "disjointe ", "disjoint "),
  SUBSTITUE("Substitué", "Substitué", "substituée ", "substitué "),
  TRANSFERE("Transféré", "Transféré", "transférée ", "transféré "),
  INITIALE("Initiale", "", "initiale ", "initial "),
  MODIFIE_MORT_NE("Modifié mort né", "Mort né", "modifiée mort né "),
  SANS_ETAT("Sans état juridique", "", "sans état juridique"),
  DENONCE("Dénoncé", "", "dénoncé"),
  REMPLACE("Remplacé", "", "remplacé");


  private final String value;

  private final String preposition;
  private final String prepositionMasc;
  private final String actionFinale;

  private static final List<String> etatFinStrings = Arrays.asList("ABROGE", "ANNULE", "PERIME", "MODIFIE", "TRANSFERE","REMPLACE");

  private EtatJuridique(String value, String actionFinale, String preposition, String prepMasc) {
      this.value = value;
      this.preposition = preposition;
      this.prepositionMasc = prepMasc;
      this.actionFinale = actionFinale;
  }

  private EtatJuridique(String value, String actionFinale, String preposition) {
      this.value = value;
      this.preposition = preposition;
      this.prepositionMasc = preposition;
      this.actionFinale = actionFinale;
  }

  public String getValue() {
      return value;
  }

  public String getPreposition() {
      return preposition;
  }

  public static EtatJuridique getEnumFromString(String strEtat) {

      if (strEtat != null && !strEtat.isEmpty()) {
        try {
            return EtatJuridique.valueOf(strEtat);
        } catch (Exception e) {
            return SANS_ETAT;
        }
      }
      return SANS_ETAT;
  }

  public static EtatJuridique getEnumFromValue(String searchString) {
      for (EtatJuridique v : values()) {
        if (v.getValue().equals(searchString)) {
            return v;
        }
      }
      return EtatJuridique.SANS_ETAT;
  }

  public Date returnDateVersionForState(Date dateDebut, Date dateFin) {
      Date dateVersion = null;

      if (isEtatFin()) {
        dateVersion = dateFin;
      } else if (EtatJuridique.VIGUEUR == this || EtatJuridique.VIGUEUR_DIFF == this
            || EtatJuridique.ABROGE_DIFF == this) {
        dateVersion = dateDebut;
      }

      return dateVersion;
  }

  public boolean isEtatFin() {
      return EtatJuridique.ABROGE == this || EtatJuridique.ANNULE == this
            || EtatJuridique.PERIME == this || EtatJuridique.MODIFIE == this
            || EtatJuridique.TRANSFERE == this;
  }

  public static boolean isEtatFin(String etatStringValue) {
      // plus performant d'utiliser les strings directement plutot que faire un valueOf + isEtatFin()
      return etatFinStrings.contains(etatStringValue);
  }

  public static Date returnDateVersionForState(String etat, Date dateDebut, Date dateFin) {
      EtatJuridique etatEnum = Strings.isNullOrEmpty(etat) ? INITIALE
            : EtatJuridique.getEnumFromString(etat);

      return etatEnum.returnDateVersionForState(dateDebut, dateFin);
  }

  public String getPrepositionMasc() {
      return prepositionMasc;
  }

  public String getActionFinale() {
      return actionFinale;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (EtatJuridique enumElem : EtatJuridique.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }
}
