package fr.gouv.lf.commons.impl.enums.sort;

/**
 * Enumeration des parametres de tri pour le fonds CNIL.
 *
 * @author Sopra-Steria.
 */
public enum CnilSort {
  // Pertinence (Par défaut) (descendant)
  PERTINENCE,
  DATE_DECISION_DESC,
  DATE_DECISION_ASC,
  DATE_DELIBERATION_DESC,
  DATE_DELIBERATION_ASC,
  ID_DESC,
  ID_ASC;
}
