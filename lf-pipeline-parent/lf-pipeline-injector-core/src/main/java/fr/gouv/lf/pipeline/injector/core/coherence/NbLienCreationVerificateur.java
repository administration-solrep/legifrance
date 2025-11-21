package fr.gouv.lf.pipeline.injector.core.coherence;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class NbLienCreationVerificateur extends RegleVerificateurGeneral {
  private int nbLiensCreation = 0;

  public NbLienCreationVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence) {
      super(objetEnCours, detailParent, "LIENS_CREATION", gestionnaireCoherence);
  }

  /**
   * On compte les liens de création
   */
  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      String typeLien = lienCourant.getLinkType();
      if ("CREATION".equals(typeLien)) {
        nbLiensCreation++;
      }
  }

  /**
   * On vérifie qu'on a pas eu plus d'un lien de création
   */
  @Override
  public void termineAnalyseObjetEnCours() {
      if (nbLiensCreation > 1) {
        pushAnomalie();
      }
  }

}
