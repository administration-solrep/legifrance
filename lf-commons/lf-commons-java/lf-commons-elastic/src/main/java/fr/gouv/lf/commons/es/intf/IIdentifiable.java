package fr.gouv.lf.commons.es.intf;

/**
 * Désigne un objet identifiable (qui a un identifiant).
 *
 * @author gsimonet
 */
public interface IIdentifiable {

  /**
   * Renvoie l'identifiant de l'objet.
   *
   * @return Identifiant (peut être <code>null</code> pour en générer un automatiquement dans
   *         ElasticSearch)
   */
  String getId();

  /**
   * Modifie l'identifiant de l'objet
   *
   * @param id
   *           Nouvel identifiant de l'objet
   */
  void setId(String id);

}
