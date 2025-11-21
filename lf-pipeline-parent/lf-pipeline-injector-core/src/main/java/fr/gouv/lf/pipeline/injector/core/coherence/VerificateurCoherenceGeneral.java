package fr.gouv.lf.pipeline.injector.core.coherence;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.impl.model.chrono.LienModification;

/**
 * Classe de recherche d'anomalies fonctionnelles dans les données. On va récupérer toutes les
 * exceptions car ces traitements ne doivent pas blocker l'indexation.
 */
public class VerificateurCoherenceGeneral {
  private static Logger logger = LoggerFactory.getLogger(VerificateurCoherenceGeneral.class);
  private List<RegleVerificateurCoherence> reglesAVerifier = new ArrayList<>();

  /**
   * Va enrichir tous les vérificateurs
   *
   * @param lienCourant
   */
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      try {
        for (RegleVerificateurCoherence rvc : reglesAVerifier) {
            rvc.ajouteInfosLienCourant(lienCourant);
        }
      } catch (Exception e) {
        logger.error(
              "Une erreur est survenue lors de la vérification de la cohérence des liens de modification",
              e);
      }
  }

  /**
   * Va consolider toutes les vérifications effectuées par les vérificateurs
   */
  public void termineAnalyseObjetEnCours() {
      try {
        for (RegleVerificateurCoherence rvc : reglesAVerifier) {
            rvc.termineAnalyseObjetEnCours();
        }
      } catch (Exception e) {
        logger.error(
              "Une erreur est survenue lors de la fin de vérification de la cohérence de l'objet",
              e);
      }
  }
}
