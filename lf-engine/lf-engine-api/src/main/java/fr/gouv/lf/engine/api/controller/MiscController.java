package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.response.ElasticDataResponse;
import fr.gouv.lf.engine.api.model.response.misc.DatesWithNoJoResponse;
import fr.gouv.lf.engine.api.model.response.misc.YearsWithNoTableResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;

/**
 * Controller permettant d'accéder à diverses informations
 */
@RequestMapping("/misc")
@Tag(name = EngineControllerConstants.MISC_CONTROLLER)
public interface MiscController {

  @RequestMapping(
        value = "/yearsWithoutTable",
        method = RequestMethod.GET,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste des années sans table", description = "Permet de récupérer l'ensemble des années sans table annuelle")
  public YearsWithNoTableResponse getYearsWithoutTable();

  @RequestMapping(
        value = "/datesWithoutJo",
        method = RequestMethod.GET,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste des dates sans JO", description = "Permet de récupérer l'ensemble des dates pour lesquelles il n'existe pas de Journal Officiel")
  public DatesWithNoJoResponse getDatesWithoutJo();

  @RequestMapping(value = "/commitId", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
    summary = "Informations déploiement et versionning",
    description = "Récupère les informations relatives au déploiement et au versionning de l'application")
  public Map<String, String> getCommitId();

  @RequestMapping(value = "/elasticInfo", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
    summary = "Informations indexations",
        description = "Récupère les informations relatives aux différents indexes de données Elasticsearch")
  public ElasticDataResponse getElasticInfo();

}
