package fr.gouv.lf.commons.es.config;

/**
 * Désigne un pipeline d'indexation dans un cluster ElasticSearch.
 *
 * @author gsimonet
 *
 */
public interface IPipeline {

  /**
   * Retourne l'identifiant technique unique du pipeline.
   *
   * @return identifiant du pipeline
   */
  String getId();

}
