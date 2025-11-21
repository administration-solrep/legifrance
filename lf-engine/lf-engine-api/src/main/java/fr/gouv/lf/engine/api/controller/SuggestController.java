package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestPdcRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Controlleur regroupant les fonctions de suggestion
 *
 * @author gsimonet
 *
 */
@RequestMapping("/suggest")
@Tag(name = EngineControllerConstants.SUGGEST_CONTROLLER)
public interface SuggestController extends EngineController {

  /**
   * Recherche sur tous les éléments
   *
   * @param request
   *
   * @return searchResponse
   */
  @RequestMapping(
        value = "",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Suggestions de résultats",
    description = "Effectue les diverses suggestions sur les différents fonds à partir d'une chaine de caractères et de la liste des fonds sélectionnés")
  public SuggestResponse crossSearch(@Schema(
        description = "Critères de recherche de suggestion (texte et fonds ciblés)") SuggestSupplyRequest request);

  @RequestMapping(
        value = "acco",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Suggestions des siret et raisons sociale pour les accords",
    description = "Effectue les suggestions siret et raisons sociales sur les accords d'entreprise à partir d'une chaine de caractères")
  public SuggestAccoResponse siretRcSuggest(
        @Schema(description = "Critères de recherche de suggestion (texte)") SuggestRequest request);

  @RequestMapping(
          value = "pdc",
          method = RequestMethod.POST,
          consumes = MediaType.APPLICATION_JSON_VALUE,
          produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
          summary = "Suggestions des libellés pour les plans de classement",
    description = "Effectue les suggestions des libellés sur les plans de classements à partir d'une chaine de caractères")
  public SuggestResponse pdcSuggest(
          @Schema(description = "Critères de recherche de suggestion (texte)") SuggestPdcRequest request);

}
