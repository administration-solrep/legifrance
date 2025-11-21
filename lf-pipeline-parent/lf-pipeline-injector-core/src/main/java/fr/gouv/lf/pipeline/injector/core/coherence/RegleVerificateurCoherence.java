package fr.gouv.lf.pipeline.injector.core.coherence;

import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public interface RegleVerificateurCoherence {
  public void ajouteInfosLienCourant(LienModification lienCourant);

  public void termineAnalyseObjetEnCours();
}
