package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RequestMapping("/file")
@Tag(name = EngineControllerConstants.FILE_CONTROLLER)
public interface FileController extends EngineController {

  @RequestMapping(
        value = "/jo/{type}/{id}",
        method = RequestMethod.GET,
        produces = MediaType.APPLICATION_PDF_VALUE)
  @Operation(
        summary = "Accès au journal officiel",
        description = "Récupération du journal officiel au format numérique par son type et son identifiant")
  public ResponseEntity<StreamingResponseBody> getJo(
        String type,
        String id) throws Exception;

  @RequestMapping(
        value = "/all/{type}/{id}",
        method = RequestMethod.GET)
  @Operation(
        summary = "Accès a tout type de fichier",
        description = "Récupération d'un fichier au format numérique")
  public ResponseEntity<StreamingResponseBody> getFile(
        String type,
        String id) throws Exception;

  @RequestMapping(value = "/checkFileValidity", method = RequestMethod.GET)
  @Operation(
        summary = "Validation de la signature d'un fichier",
        description = "Vérifie la validité du fichier correspondant à l'identifiant transmis")
  public String checkFileValidity(String id);

  @RequestMapping(value = "/getFileMetadata", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Récuperation des métadonnées d'un fichier",
        description = "Récupère les métadonnées du fichier correspondant à l'identifiant transmis")
  public FileMetadata getFileMetadata(String id);

}
