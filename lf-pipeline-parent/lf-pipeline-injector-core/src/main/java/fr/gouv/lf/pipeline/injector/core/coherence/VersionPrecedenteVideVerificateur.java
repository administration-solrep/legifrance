package fr.gouv.lf.pipeline.injector.core.coherence;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class VersionPrecedenteVideVerificateur extends RegleVerificateurGeneral {
  private String natureTexte;

  public VersionPrecedenteVideVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence, String natureTexte) {
      super(objetEnCours, detailParent, "VERSION_PRECEDENTE_VIDE", gestionnaireCoherence);
      this.natureTexte = natureTexte;
  }

  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      // On ne fait rien par rapport aux liens
  }

  @Override
  public void termineAnalyseObjetEnCours() {
      String versionPrecedente = objetEnCours.detailLectureChrono().getVersionPrecedente();
      // On lève une anomalie s'ile est vide ou null et qu'on est pas dans un code
      if ((!"CODE".equals(natureTexte))
            && ((versionPrecedente == null) || ("".equals(versionPrecedente)))) {
        pushAnomalie();
      }
  }

}
