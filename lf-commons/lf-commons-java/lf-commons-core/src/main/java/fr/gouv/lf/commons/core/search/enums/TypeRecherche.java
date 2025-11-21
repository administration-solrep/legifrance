package fr.gouv.lf.commons.core.search.enums;

public enum TypeRecherche {
  /**
   * Query_string champ lemmatisé operator OR
   */
  UN_DES_MOTS,
  /**
   * match phrase champ non lemmatisé
   */
  EXACTE,
  /**
   * query string operator AND lemmatisé
   */
  TOUS_LES_MOTS_DANS_UN_CHAMP,
  /**
   * must not query string non lemmatisé operator OR
   */
  AUCUN_DES_MOTS,
  /**
   * must not match phrase champ non lemmatisé
   */
  AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION

}
