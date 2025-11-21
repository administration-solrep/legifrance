package fr.gouv.lf.commons.es.impl.binary;

import java.io.IOException;
import java.io.StringReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.DeleteIndexRequest;
import co.elastic.clients.elasticsearch.indices.PutMappingRequest;
import co.elastic.clients.elasticsearch.indices.UpdateAliasesRequest;
import co.elastic.clients.elasticsearch.indices.update_aliases.AddAction;
import co.elastic.clients.elasticsearch.indices.update_aliases.RemoveAction;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.es.IServiceAdmin;
import fr.gouv.lf.commons.es.config.IClusterKey;
import fr.gouv.lf.commons.es.config.IIndex;
import fr.gouv.lf.commons.es.context.DefaultEsContext;
import fr.gouv.lf.commons.es.context.EsContext;

/**
 * Services d'administration ElasticSearch.
 *
 * @author gsimonet
 */
public class EsServiceAdmin implements IServiceAdmin {

  /** Contexte ElasticSearch. */
  private final EsContext context;

  /** Cluster géré par le service. */
  private final IClusterKey clusterKey;

  private static Logger logger = LoggerFactory.getLogger(EsServiceAdmin.class);

  /**
   * Initialise un nouveau service d'administration ElasitcSearch pour le cluster et la
   * configuration par défaut.
   */
  public EsServiceAdmin() {
      this(DefaultEsContext.instance(), null);
  }

  /**
   * Initialise un nouveau service d'administration ElasitcSearch.
   *
   * @param context
   *           Contexte ElasticSearch
   * @param clusterKey
   *           Cluster à gérer (ou <code>null</code> en l'absence de cluster)
   */
  public EsServiceAdmin(EsContext context, IClusterKey clusterKey) {
      super();

      EngineValidate.notNull(context, ValidationProperties.ES_CONTEXT_NULL);

      this.context = context;
      this.clusterKey = clusterKey;
  }

  protected ElasticsearchClient  getClient() {
	  return context.getReadClient(clusterKey);
  }


  @Override
  public void createIndex(IIndex index) {
      createIndex(CreateIndexRequest.of(cir -> cir.index(index.getName())));
  }


  
  @Override
  public void putMapping(IIndex index, String jsonMapping) {
      try {
    	  getClient().indices().putMapping(PutMappingRequest.of(pmr -> pmr
			  .index(index.getName())
			  .withJson(new StringReader(jsonMapping))));
      } catch (IOException e) {
        TechnicalException technicalException = new TechnicalException(
              "Problème lors de la création de l'alias", e);
        logger.error(technicalException.getMessage(), technicalException);
        throw technicalException;
      }
  }

  @Override
  public void putTemplateMapping(String templateName, String jsonMapping) {
    try {
      getClient().indices().putMapping(PutMappingRequest.of(p -> p
              .index(templateName)
              .withJson(new StringReader(jsonMapping))));
    } catch (IOException e) {
      throw new TechnicalException("Erreur lors de l'enregistrement du mapping", e);
    }
  }

  @Override
  public void createIndexWithSetting(IIndex index, String jsonSettings) {
      createIndex(CreateIndexRequest.of(cir -> cir
    		  .index(index.getName())
    		  .settings(s -> s.withJson(new StringReader(jsonSettings)))
			));
  }
  
  private void createIndex(CreateIndexRequest createIndexRequest) {
      try {
    	  getClient().indices().create(createIndexRequest);
      } catch (IOException e) {
        TechnicalException technicalException = new TechnicalException(
              "Problème lors de la création d'un index", e);
        logger.error(technicalException.getMessage(), technicalException);
        throw technicalException;
      }
  }

  @Override
  public void deleteIndex(IIndex index) {
      try {
        getClient().indices().delete(DeleteIndexRequest.of(dir -> dir.index(index.getName())));
      } catch (IOException e) {
        TechnicalException technicalException = new TechnicalException(
              "Problème lors de la suppression d'un index", e);
        logger.error(technicalException.getMessage(), technicalException);
        throw technicalException;
      }
  }

  @Override
  public boolean indexExists(IIndex index) {
      try {
        return getClient().indices().exists(er -> er.index(index.getName())).value();
      } catch (IOException e) {
        TechnicalException technicalException = new TechnicalException(
              "Problème lors du test de l'index", e);
        logger.error(technicalException.getMessage(), technicalException);
        throw technicalException;
      }
  }



  @Override
  public void addIndexAlias(IIndex index, String alias) {
     try {
       getClient().indices().updateAliases(uar -> uar.actions(a -> a.add(aa -> aa.index(index.getName()).alias(alias))));
     } catch (IOException e) {
       TechnicalException technicalException = new TechnicalException(
             "Problème lors de la création de l'alias", e);
       logger.error(technicalException.getMessage(), technicalException);
       throw technicalException;
     }
  }


  @Override
  public void removeIndexAlias(IIndex index, String alias) {
     try {
       getClient().indices().updateAliases(uar -> uar.actions(a -> a.remove(ra -> ra.index(index.getName()).alias(alias))));
     } catch (IOException e) {
       TechnicalException technicalException = new TechnicalException(
             "Problème lors de suppression d'un alias d'index", e);
       logger.error(technicalException.getMessage(), technicalException);
       throw technicalException;
     }
  }


  @Override
  public void modifyAlias(String alias, IIndex[] indicesToRemove, IIndex[] indicesToAdd) {

    UpdateAliasesRequest request = UpdateAliasesRequest.of(uar -> uar
		.actions(actions -> {
		  if (indicesToRemove != null) {
			for (IIndex index : indicesToRemove) {
			  actions.remove(RemoveAction.of(r -> r.index(index.getName()).alias(alias)));
			}
		  }
		  if (indicesToAdd != null) {
			for (IIndex index : indicesToAdd) {
			  actions.add(AddAction.of(aa -> aa.index(index.getName()).alias(alias)));
			}
		  }
		  return actions;
		}));
    
     try {
      getClient().indices().updateAliases(request);
     } catch (IOException e) {
       TechnicalException technicalException = new TechnicalException(
             "Problème lors de mise à jour d'un alias d'index", e);
       logger.error(technicalException.getMessage(), technicalException);
       throw technicalException;
     }
  }


  public void clearRequestCache(IIndex index) {
    try {
       getClient().indices().clearCache(ccr -> ccr.index(index.getName()));
     } catch (IOException e) {
       TechnicalException technicalException = new TechnicalException(
             "Problème lors du nettoyage du cache de requêtes", e);
       logger.error(technicalException.getMessage(), technicalException);
       throw technicalException;
     }
  }


}
