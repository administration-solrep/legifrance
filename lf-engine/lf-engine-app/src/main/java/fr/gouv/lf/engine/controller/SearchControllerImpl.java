package fr.gouv.lf.engine.controller;

import fr.gouv.lf.commons.core.exceptions.DataValidationException;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.engine.api.controller.SearchController;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchNearestVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implémentation du controlleur de recherche
 *
 * @author gsimonet
 *
 */
@RestController
public class SearchControllerImpl implements SearchController {

  private static final Logger logger = LoggerFactory.getLogger(SearchControllerImpl.class);

  @Autowired
  SearchService searchService;

  public SearchControllerImpl() {
    super();
  }

  @Override
  public SearchNearestVersionResponse searchNearestVersion(@RequestBody SearchNearestVersionRequest request) {
    logger.debug("Search nearest code version : {} {} {}", request.getCidText(), request.getDate(), request.getCidSection());
    return searchService.searchNearestVersion(request);
  }

  @Override
  public SearchCanonicalVersionResponse searchCanonicalVersion(@RequestBody SearchCanonicalVersionRequest request) {
    logger.debug("Search canonical version : {} {} {}", request.getCidText(), request.getDate(), request.getCidSection());
    return searchService.searchCanonicalVersion(request);
  }

  @Override
  public SearchCanonicalArticleVersionResponse searchCanonicalArticleVersion(@RequestBody ArticleRequest request) {
    logger.debug("Search articles version : {} ", request.getId());
    return searchService.searchCanonicalArticleVersion(request);
  }

  @Override
  public SearchResponseDTO search(@RequestBody SearchRequestDTO jsonRequest) {
    if (jsonRequest.getRecherche().getChamps().toString().length() > 500) {
      throw new DataValidationException("La requête saisie est trop longue, veuillez la simplifier");
    }
    return searchService.search(jsonRequest);
  }

}
