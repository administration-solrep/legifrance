package fr.gouv.lf.commons.es.config;

/**
 * Désigne un index ElasticSearch.
 *
 * @author gsimonet
 */
public interface IIndex {

  /**
   * Retourne le nom technique de l'index ElasticSearch.
   *
   * @return Nom de l'index
   */
  String getName();

}
