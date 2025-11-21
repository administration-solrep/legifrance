package fr.gouv.lf.pipeline.injector.core.coherence;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class EvenementCLPourObjetVerificateur extends RegleVerificateurGeneral {
  private boolean evenementCree = false;
  private String natureTexte;

  public EvenementCLPourObjetVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence, String natureTexte) {
      super(objetEnCours, detailParent, "EVENEMENT_CL_MANQUANT", gestionnaireCoherence);
      this.natureTexte = natureTexte;
  }

  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      evenementCree = true;
  }

  @Override
  public void termineAnalyseObjetEnCours() {
      if ((!evenementCree) && ("CODE".equals(natureTexte))) {
        pushAnomalie();
      }
  }

}
