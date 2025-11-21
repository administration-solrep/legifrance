package fr.gouv.lf.commons.core.search.enums;

/**
 * Type de pagination en cours d'utilisation
 * <p>
 * Ce type de pagination est utile pour les fonds permettant des paginations différentes selon
 * le contexte
 * <p>
 * Par exemple : code qui a par défaut une pagination par texte sauf si on ne trouve qu'un seul
 * code alors on passe sur une pagination par article
 * <p>
 * C'est engine qui définit le type de pagination en cours d'utilisation. Engine retourne le type
 * de pagination en cours dans sa réponse, il faut lui transmettre la même information dans les
 * requêtes suivantes pour rester sur la même pagination. Si la pagination doit changer, engine
 * l'indiquera dans sa nouvelle réponse
 */
public enum TypePagination {

  DEFAUT,
  ARTICLE;

}
