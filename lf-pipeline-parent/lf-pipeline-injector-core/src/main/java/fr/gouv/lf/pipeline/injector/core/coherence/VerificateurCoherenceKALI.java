package fr.gouv.lf.pipeline.injector.core.coherence;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;

/**
 * Classe de recherche d'anomalies fonctionnelles dans les données. On va récupérer toutes les
 * exceptions car ces traitements ne doivent pas blocker l'indexation.
 */
public class VerificateurCoherenceKALI extends VerificateurCoherenceGeneral {
  private List<RegleVerificateurCoherence> reglesAVerifier = new ArrayList<>();

  public VerificateurCoherenceKALI(LecteurChrono objetEnCours,
        GestionnaireCoherence gestionnaireCoherence, String natureTexte) {
      // On ne retient pas le parent KALI
      DetailContext detailParent = new DetailContext();
      reglesAVerifier.add(new ToutesVersionsKALIPresentesVerificateur(objetEnCours, detailParent,
            gestionnaireCoherence));
  }

}
