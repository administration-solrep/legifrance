package fr.gouv.lf.engine.factory.get;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import fr.gouv.lf.engine.service.QueryUtil;

public abstract class AbstractGetFactory<T> implements IGetFactory<T> {

  private static final Logger logger = LoggerFactory.getLogger(AbstractGetFactory.class);

  public SearchRequest.Builder build(Object... args) {
      SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndex());
      try {
        buildQuery(searchRequest, args);
      } catch (NullPointerException e){
        // Mantis 16315
        NullPointerException npe = new NullPointerException("Une erreur est survenue lors de la création de la requête ES. " +
          "L'ID/CID du document à rechercher est null ou vide");
        npe.setStackTrace(e.getStackTrace());
        throw npe;
      }

      logger.debug("SearchRequest : {}", searchRequest);

      return searchRequest;
  }
}
