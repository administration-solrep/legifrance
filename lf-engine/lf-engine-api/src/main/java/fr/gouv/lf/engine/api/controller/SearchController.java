package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchNearestVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Controlleur regroupant les fonctions de recherche
 *
 * @author gsimonet
 *
 */
@RequestMapping("/search")
@Tag(name = EngineControllerConstants.SEARCH_CONTROLLER)
public interface SearchController extends EngineController {

  /**
   * Recherche la version la plus proche d'un code à une date donnée.
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/nearestVersion",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Récupération des infos de la version la plus proche",
        description = "Permet de récupérer le titre et la section de la version d'un texte la plus proche d'une date donnée")
  public SearchNearestVersionResponse searchNearestVersion(@Schema(
        description = "Date de recherche / Identifiant commun du texte / Identifiant commun de la section") SearchNearestVersionRequest request);

  @RequestMapping(
        value = "",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Recherche générique des documents indexés",
        description = "Permet de faire une recherche de documents. On peut préciser le fond, les filtres textuels, les facettes et la pagination")
  public SearchResponseDTO search(@Schema(
        description = "Requête de recherche porteur du/des fonds ciblés, des filtres et des informations de pagination") SearchRequestDTO jsonRequest);


  @RequestMapping(
      value = "/canonicalVersion",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Récupération des infos de la version canonique",
      description = "Permet de récupérer la date de debut de la version canonique d'un texte ")
  public SearchCanonicalVersionResponse searchCanonicalVersion(@Schema(
      description = "Date de recherche / Identifiant commun du texte / Identifiant commun de la section") SearchCanonicalVersionRequest request);

  @RequestMapping(
      value = "/canonicalArticleVersion",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Récupération des versions de l'article",
      description = "Permet de récupérer les versions d'un article ")
  public SearchCanonicalArticleVersionResponse searchCanonicalArticleVersion(@Schema(
      description = "Identifiant commun de l'article") ArticleRequest request);
}
