package fr.gouv.lf.www.consult.bocc.service;

import fr.gouv.lf.www.consult.bocc.dto.BoccDTO;

/**
 * Interface permettant d'acceder au service de recuperation des metadonnees
 * pour la recuperation d'un PDF BOCC.
 *
 * @author Sopra-Steria.
 */
public interface IBoccConsultService {

  /**
   * Methode permettant de fournir les metadonnees d'un PDF BOCC.
   *
   * @param id ID du PDF a recuperer,
   * @param isForGlobalBocc {@code true} s'il s'agit d'un PDF lie a un BOCC global, {@code false} s'il s'agit d'un PDF
   * lie a un BOCC texte unitaire.
   * @return Les metadonnees d'un PDF BOCC cible.
   */
  BoccDTO getBoccTextPdfMetadata(String id, boolean isForGlobalBocc);
}
