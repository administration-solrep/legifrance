package fr.gouv.lf.www.consult.bocc.repository;

import fr.gouv.lf.engine.api.model.request.consult.BoccConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultBoccResponse;

/**
 * Interface permettant d'acceder au repository de recuperation des metadonnees
 * pour la recuperation d'un PDF BOCC.
 *
 * @author Sopra-Steria.
 */
public interface IBoccConsultRepository {

  /**
   * Methode permettant de fournir les metadonnees d'un PDF BOCC.
   *
   * @param request Requete contenant les parametres de recherche du PDF BOCC cible.
   * @return Les metadonnees d'un PDF BOCC cible.
   */
  ConsultBoccResponse getBoccTextPdfMetadata(BoccConsultRequest request);
}
