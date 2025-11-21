package fr.gouv.lf.pipeline.injector.core.coherence;


import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class ToutesVersionsKALIPresentesVerificateur extends RegleVerificateurGeneral {
  private boolean versionAjoutee=false;

  public ToutesVersionsKALIPresentesVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence) {
      super(objetEnCours, detailParent, "VERSION_KALI_ABSENTE", gestionnaireCoherence);
  }

  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      versionAjoutee=true;
  }

  @Override
  public void termineAnalyseObjetEnCours() {
      // La version n'est pas ajoutée, on remonte l'erreur
      if (versionAjoutee==false) {
        pushAnomalie();
      }
  }

}
