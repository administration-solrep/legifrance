package fr.gouv.lf.pipeline.injector.core.coherence;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class AbrogeSansLienVerificateur extends RegleVerificateurGeneral {
  private boolean lienAbrogationTrouve = false;

  public AbrogeSansLienVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence) {
      super(objetEnCours, detailParent, "ABROGE_SANS_LIEN", gestionnaireCoherence);
  }

  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      String typeLien = lienCourant.getLinkType();
      if (("ABROGATION".equals(typeLien)) || ("ABROGE".equals(typeLien))) {
        lienAbrogationTrouve = true;
      }

  }

  @Override
  public void termineAnalyseObjetEnCours() {
      if ("ABROGE".equals(objetEnCours.detailLectureChrono().getEtatJuridique())) {
        if (!lienAbrogationTrouve) {
            pushAnomalie();
        }
      }
  }

}
