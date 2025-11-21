package fr.gouv.lf.pipeline.injector.core.coherence;

import java.util.HashMap;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class PlusieursLiensAbrogationVerificateur extends RegleVerificateurGeneral {
  private HashMap<String, String> listeLienAbro = new HashMap<String, String>();

  public PlusieursLiensAbrogationVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence) {
      super(objetEnCours, detailParent, "10352_PLUSIEURS_LIENS_ABRO", gestionnaireCoherence);
  }

  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      String typeLien = lienCourant.getLinkType();
      String sensLien = lienCourant.getLinkOrientation();
      String idSource = lienCourant.getArticleId();
      if ((("ABROGATION".equals(typeLien)) && ("source".equals(sensLien)))
            || (("ABROGE".equals(typeLien)) && ("cible".equals(sensLien)))

      ) {
        // On ne compte pas les doublons de liens, seuls ceux
        // avec des sources différentes
        listeLienAbro.put(idSource, idSource);
      }
  }

  @Override
  public void termineAnalyseObjetEnCours() {
      // On a plus d'un lien d'abrogation, on remonte l'erreur
      if (listeLienAbro.size()>1) {
        pushAnomalie();
      }
  }

}
