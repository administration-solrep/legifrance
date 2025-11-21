package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiArticleRequest;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiTextRequest;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.chrono.HasChronolegiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Controlleur regroupant les fonctions de recherche de version
 *
 * @author gsimonet
 *
 */
@RequestMapping("/chrono")
@Tag(name = EngineControllerConstants.CHRONO_CONTROLLER)
public interface ChronoController extends EngineController {

  /**
   * Recherche une version chrono par les identifiants du texte et d'un de ses éléments (article ou
   * section)
   *
   * @param request
   *
   * @return searchResponse
   */
  @RequestMapping(
        value = "/textCid",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Version d'un texte",
    description = "Récupère une version spécifique d'un texte à partir de l'identifiant du texte")
  public ChronolegiResponse getVersionByTextCid(
        @Schema(description = "Identifiant technique du texte", requiredMode = Schema.RequiredMode.REQUIRED) ChronoLegiTextRequest request);

  /**
   * Vérifie si un texte possède des versions de chrono
   * section)
   *
   * @param textCid
   *
   * @return searchResponse
   */
  @RequestMapping(
        value = "/textCid/{textCid}",
        method = RequestMethod.GET,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Vérifie si un texte possède des versions",
    description = "Indique si un texte possède des versions chrono à partir de l'identifiant du texte")
  public HasChronolegiResponse hasVersionByTextCid(
        String textCid);

  /**
   * Recherche une version chrono par l'identifiant du texte
   *
   * @param request
   *
   * @return searchResponse
   */
  @RequestMapping(
        value = "/textCidAndElementCid",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Extrait d'une version d'un texte",
    description = "Récupère un extrait (section ou article) d'une version spécifique d'un texte à partir des identifiants du texte et de l'extrait (section ou article)")
  public ChronolegiResponse getVersionByTextCidAndElementCid(@Schema(
        description = "Identifiants techniques du texte et de l'extrait ciblé (article ou section)",
        requiredMode = Schema.RequiredMode.REQUIRED) ChronoLegiArticleRequest request);

}
