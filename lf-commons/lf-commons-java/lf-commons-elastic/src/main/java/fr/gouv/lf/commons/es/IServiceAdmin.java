package fr.gouv.lf.commons.es;

import fr.gouv.lf.commons.es.config.IIndex;

/**
 * Service d'administration d'un moteur ElasticSearch.
 *
 * @author gsimonet
 */
public interface IServiceAdmin {

  // ----------------------------------------------------- Gestion des index.

  /**
   * Demande la création d'un nouvel index. La fonction est synchrone et ne rend la main qu'une
   * fois l'index créé.
   *
   * @param index
   *           Description de l'index à créer
   */
  void createIndex(IIndex index);

  /**
   * Demande la création d'un nouvel index avec des paramètres spécifiques. La fonction est
   * synchrone et ne rend la main qu'une fois l'index créé.
   * <p>
   * Exemple de configuration :
   *
   * <pre>
   * {
   *     "number_of_replicas": 1
   * }
   * </pre>
   *
   * @param index
   *           Description de l'index à créer
   * @param settings
   *           Description JSON de la configuration de l'index à créer
   * @see <a href=
   *      "https://www.elastic.co/guide/en/elasticsearch/guide/current/_index_settings.html"> Index
   *      Settings</a>
   */
  void createIndexWithSetting(IIndex index, String settings);

  /**
   * Demande la suppression d'un index existant. La fonction est synchrone et ne rend la main
   * qu'une fois l'index supprimé.
   *
   * @param index
   *           Description de l'index à supprimer
   */
  void deleteIndex(IIndex index);

  /**
   * Teste l'existance d'un index dans ElasticSearch.
   *
   * @param index
   *           Description de l'index dont il faut tester la présence
   * @return <code>true</code> si l'index existe, <code>false</code> sinon
   */
  boolean indexExists(IIndex index);

  /**
   * Met en place un mapping spécifique pour un type de document indexé.
   * <p>
   * Exemple de mapping pour le type <code>book</code> :
   *
   * <pre>
   * {
   *  "book": {
   *      "properties": {
   *          "author": {
   *              "type": "string"
   *          },
   *          "pages": {
   *              "type": "nested",
   *              "properties": {
   *                  "text": {
   *                      "type": "string"
   *                  }
   *              }
   *          }
   *      }
   *  }
   * }
   * </pre>
   *
   * @param indexType
   *           Type auquel associer le mapping
   * @param mapping
   *           Description en JSON du mapping
   * @see <a href= "https://www.elastic.co/guide/en/elasticsearch/reference/current/mapping.html">
   *      Mapping</a>
   */
  
  void putMapping(IIndex index, String mapping);

  /**
   * Charge un modèle d'index dans ElasticSearch.
   * <p>
   * Exemple de modèle d'index :
   *
   * <pre>
   * {
   *  "template": "library_*",
   *  "settings": {
   *      "number_of_shards": 2
   *  },
   *  "mappings": {
   *      "book": {
   *          "_source": {
   *              "enabled": false
   *          },
   *          "properties": {
   *              "author": {
   *                  "type": "string",
   *                  "index": "not_analyzed"
   *              }
   *          }
   *      }
   *  }
   * }
   * </pre>
   *
   * @param templateName
   *           Nom du modèle d'index
   * @param mapping
   *           Description JSON du modèle d'index
   *
   * @see <a href=
   *      "https://www.elastic.co/guide/en/elasticsearch/reference/current/indices-templates.html">
   *      Index Templates</a>
   */
  void putTemplateMapping(String templateName, String mapping);

  // ----------------------------------------------------- Gestion des alias.

  /**
   * Ajoute un index à un alias existant. La fonction est synchrone et ne rend la main qu'une fois
   * l'alias à jour.
   *
   * @param index
   *           Description de l'index à rajouter à l'alias
   * @param alias
   *           Nom de l'alias à modifier
   */
  void addIndexAlias(IIndex index, String alias);

  /**
   * Supprime un index de l'alias. La fonction est synchrone et ne rend la main qu'une fois l'alias
   * à jour.
   *
   * @param index
   *           Description de l'index à supprimer de l'alias
   * @param alias
   *           Nom de l'alias à modifier
   */
  void removeIndexAlias(IIndex index, String alias);

  /**
   * Modifie un alias en lui retirant des index et en lui rajoutant d'autres index en une seule
   * opération atomique.
   *
   * @param alias
   *           Nom de l'alias à modifier
   * @param indicesToRemove
   *           Noms des index à reitrer de l'alias
   * @param indicesToAdd
   *           Noms des index à rajouter dans l'alias
   */
  void modifyAlias(String alias, IIndex[] indicesToRemove, IIndex[] indicesToAdd);

}
