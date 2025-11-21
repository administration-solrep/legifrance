package fr.gouv.lf.www.consult.debat.services;

import fr.gouv.lf.engine.api.model.request.consult.DebatParlementaireConsultRequest;
import fr.gouv.lf.www.consult.debat.dto.DebatDTO;

/**
 * Interface d'acces au service permettant la consultation d'un PDF lie a un debat parlementaire.
 *
 * @author Sopra-Steria.
 *
 */
public interface DebatConsultService {

  /**
   * Methode permettant de consulter un debat parlementaire.
   *
   * @param request Requete HTTP.
   * @return Debat parlementaire cible.
   */
  public DebatDTO displayDebat(DebatParlementaireConsultRequest request);
}
