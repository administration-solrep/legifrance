package src.main.java.fr.gouv.lf.pipeline.injector.core.coherence;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.pipeline.injector.core.coherence.EvenementCLPourObjetVerificateur;
import fr.gouv.lf.pipeline.injector.core.coherence.GestionnaireCoherence;
import fr.gouv.lf.pipeline.injector.core.coherence.LienAbrogeSansLienVerificateur;
import fr.gouv.lf.pipeline.injector.core.coherence.ParentApresObjetVerificateur;
import fr.gouv.lf.pipeline.injector.core.coherence.PlusieursLiensAbrogationVerificateur;
import fr.gouv.lf.pipeline.injector.core.coherence.RegleVerificateurCoherence;
import fr.gouv.lf.pipeline.injector.core.coherence.VerificateurCoherenceGeneral;
import fr.gouv.lf.pipeline.injector.core.coherence.VersionPrecedenteVideVerificateur;

/**
 * Classe de recherche d'anomalies fonctionnelles dans les données. On va récupérer toutes les
 * exceptions car ces traitements ne doivent pas blocker l'indexation.
 */
public class VerificateurCoherenceLEGI extends VerificateurCoherenceGeneral {
  private List<RegleVerificateurCoherence> reglesAVerifier = new ArrayList<>();

  public VerificateurCoherenceLEGI(LecteurChrono objetEnCours, DetailContext detailParent,
        GestionnaireCoherence gestionnaireCoherence, String natureTexte) {
      // reglesAVerifier
      // .add(new NbLienCreationVerificateur(objetEnCours, detailParent, gestionnaireCoherence));
      // reglesAVerifier
      // .add(new AbrogeSansLienVerificateur(objetEnCours, detailParent, gestionnaireCoherence));
      // On coupe cette règle en attendant l'US304. Génère des faux positifs qui ne sont pas
      // pertinents
      reglesAVerifier.add(new EvenementCLPourObjetVerificateur(objetEnCours, detailParent,
            gestionnaireCoherence, natureTexte));
      reglesAVerifier.add(
            new LienAbrogeSansLienVerificateur(objetEnCours, detailParent, gestionnaireCoherence));
      reglesAVerifier.add(new VersionPrecedenteVideVerificateur(objetEnCours, detailParent,
            gestionnaireCoherence, natureTexte));
      reglesAVerifier.add(
            new ParentApresObjetVerificateur(objetEnCours, detailParent, gestionnaireCoherence));
      reglesAVerifier.add(
            new PlusieursLiensAbrogationVerificateur(objetEnCours, detailParent, gestionnaireCoherence));

  }
}
