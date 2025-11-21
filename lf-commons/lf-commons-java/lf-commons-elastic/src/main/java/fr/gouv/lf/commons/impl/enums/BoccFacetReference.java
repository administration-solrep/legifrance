package fr.gouv.lf.commons.impl.enums;

/**
 * Enumeration des types de cles utilisees pour la map de facettes (requetes & reponses).
 *
 * @author Sopra-Steria.
 */
public enum BoccFacetReference {
  /** Pour gerer la recuperation de toutes les valeurs de facettes. */
  ALL_VALUES,
  /** Pour gerer la recuperation des valeurs des emetteurs et des IDCCs associes. */
  DEP_VALUES_WITH_PARAMS,
  /** Pour gerer la recuperation des valeurs des IDCCs et des emetteurs associes. */
  IDCC_VALUES_WITH_PARAMS,
  /** Pour gerer la recuperation de la valeur du titre. */
  TITLE_VALUE_WITH_PARAMS,
  /** Pour gerer la recuperation des valeurs specifiques des emetteurs et des IDCCs selectionnes. */
  SPECIFIC_VALUES,
  /** Pour gerer la recuperation des valeurs specifiques des IDCCs selectionnes et du titre. */
  TITLE_IDCC_SPECIFIC_VALUES;
}
