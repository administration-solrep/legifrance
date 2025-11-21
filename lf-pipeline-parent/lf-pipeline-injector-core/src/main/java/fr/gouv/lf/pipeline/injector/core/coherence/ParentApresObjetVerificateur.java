package fr.gouv.lf.pipeline.injector.core.coherence;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class ParentApresObjetVerificateur extends RegleVerificateurGeneral {

  public ParentApresObjetVerificateur(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence) {
      super(objetEnCours, detailParent, "PARENT_APRES_OBJET", gestionnaireCoherence);
  }

  @Override
  public void ajouteInfosLienCourant(LienModification lienCourant) {
      // On ne fait rien par rapport aux liens
  }

  @Override
  public void termineAnalyseObjetEnCours() {
      try {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date debutObjet = objetEnCours.detailLectureChrono().getDateDebut();
        Date debutParent = formatter.parse(detailParent.getDebut());
        if ((debutObjet != null) && (debutObjet.before(debutParent))) {
            // Si mon objet commence avant mon parent alors je lève l'anomalie
            pushAnomalie();
        }
      } catch (ParseException e) {
        // On ignore l'exception, tant pis pour la détection d'anomalie, la priorité est de ne pas
        // perturber l'indexation
      }

  }

}
