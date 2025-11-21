package fr.gouv.lf.pipeline.injector.core.coherence;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.pipeline.injector.model.coherence.DetailAnomalieVerification;

public abstract class RegleVerificateurGeneral implements RegleVerificateurCoherence {
  protected LecteurChrono objetEnCours;
  protected DetailContext detailParent;
  protected String refRegleVerification;
  private GestionnaireCoherence gestionnaireCoherence = null;

  public RegleVerificateurGeneral(LecteurChrono objetEnCours, DetailContext detailParent,
        String refRegleVerification, GestionnaireCoherence gestionnaireCoherence) {
      this.objetEnCours = objetEnCours;
      this.detailParent = detailParent;
      this.refRegleVerification = refRegleVerification;
      this.gestionnaireCoherence = gestionnaireCoherence;
  }

  protected DetailAnomalieVerification getDetailAnomalie() {
      DetailAnomalieVerification dav = new DetailAnomalieVerification();
      DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
      Date aujourdui = Calendar.getInstance().getTime();

      dav.setIdDetailAnomalie(
            refRegleVerification + "_" + objetEnCours.detailLectureChrono().getId());
      dav.setReferenceAnomalie(refRegleVerification);
      dav.setDateMiseAJour(formatter.format(aujourdui));
      dav.setIdObjet(objetEnCours.detailLectureChrono().getId());
      dav.setCidObjet(objetEnCours.detailLectureChrono().getCid());
      dav.setDateDebutObjet(formatter.format(objetEnCours.detailLectureChrono().getDateDebut()));
      dav.setDateFinObjet(formatter.format(objetEnCours.detailLectureChrono().getDateFin()));
      dav.setNumeroVersion(objetEnCours.detailLectureChrono().getNum());
      dav.setIdParent(detailParent.getId());
      dav.setCidParent(detailParent.getCid());
      dav.setDateDebutParent(detailParent.getDebut());
      dav.setDateFinParent(detailParent.getFin());

      return dav;
  }

  protected void pushAnomalie() {
      gestionnaireCoherence.ajouteAnomalie(getDetailAnomalie());
  }
}
