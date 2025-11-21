package fr.gouv.lf.pipeline.injector.model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.EtatJuridique;

/**
 * Valeur de "l'état courant" correspondant aux différents états Juridiques
 */
public enum EtatCourant {
  UNHANDLED(-1, EtatJuridique.MODIFIE, EtatJuridique.TRANSFERE, EtatJuridique.MODIFIE_MORT_NE),

  INITIALE(0, EtatJuridique.INITIALE),

  FIN(1, EtatJuridique.DISJOINT, EtatJuridique.PERIME, EtatJuridique.ANNULE, EtatJuridique.ABROGE),

  VIGUEUR_DIFFEREE(2, EtatJuridique.VIGUEUR_DIFF),

  VIGUEUR(3, EtatJuridique.VIGUEUR, EtatJuridique.ABROGE_DIFF);

  private int currencyScore;
  private List<EtatJuridique> synonyms;

  private EtatCourant(int score, EtatJuridique... synonyms) {
      this.currencyScore = score;
      this.synonyms = Arrays.asList(synonyms);
  }

  public boolean isMoreCurrentThan(EtatCourant etat) {
      return currencyScore > etat.currencyScore;
  }

  private boolean hasSynonym(String label) {
      String trimmed = label.trim();
      String upperCased = trimmed.toUpperCase();
      Stream<String> synNames = synonyms.stream().map(EtatJuridique::name);
      return synNames.anyMatch(syn -> syn.equals(upperCased));
  }

  public static EtatCourant toEtatSection(String etatTxt) {
      if (StringUtils.isBlank(etatTxt) || EtatCourant.INITIALE.hasSynonym(etatTxt)) {
        return EtatCourant.INITIALE;
      } else if (EtatCourant.FIN.hasSynonym(etatTxt)) {
        return EtatCourant.FIN;
      } else if (EtatCourant.VIGUEUR_DIFFEREE.hasSynonym(etatTxt)) {
        return EtatCourant.VIGUEUR_DIFFEREE;
      } else if (EtatCourant.VIGUEUR.hasSynonym(etatTxt)) {
        return EtatCourant.VIGUEUR;
      } else if (EtatCourant.UNHANDLED.hasSynonym(etatTxt)) {
        return EtatCourant.UNHANDLED;
      } else {
        throw new IllegalArgumentException(
              "L'etat " + etatTxt + " ne correspond à aucun etat possible.");
      }
  }
}
