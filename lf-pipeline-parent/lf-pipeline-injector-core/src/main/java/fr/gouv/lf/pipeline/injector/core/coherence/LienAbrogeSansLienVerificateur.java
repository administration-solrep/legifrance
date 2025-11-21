package fr.gouv.lf.pipeline.injector.core.coherence;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class LienAbrogeSansLienVerificateur extends RegleVerificateurGeneral {
  private boolean lienAbrogationTrouve = false;

  public LienAbrogeSansLienVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence) {
      super(objetEnCours, detailParent, "9972_LIEN_ABROGE_SEUL", gestionnaireCoherence);
  }

  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      String typeLien = lienCourant.getLinkType();
      String sensLien = lienCourant.getLinkOrientation();
      if ((("ABROGATION".equals(typeLien)) && ("source".equals(sensLien)))
            || (("ABROGE".equals(typeLien)) && ("cible".equals(sensLien)))

      ) {
        lienAbrogationTrouve = true;
      }
  }

  @Override
  public void termineAnalyseObjetEnCours() {
      // On n'est pas abrogé, pourtant on a trouvé un lien d'abrogation
      if ((!"ABROGE".equals(objetEnCours.detailLectureChrono().getEtatJuridique()))
            && (lienAbrogationTrouve)) {
        pushAnomalie();
      }
  }

}
