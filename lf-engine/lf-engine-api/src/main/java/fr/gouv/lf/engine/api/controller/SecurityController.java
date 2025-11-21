package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;
import fr.gouv.lf.engine.api.model.response.security.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lreignat
 *
 */
@RestController
@Tag(name = EngineControllerConstants.SECURITY_CONTROLLER)
@RequestMapping("security")
public interface SecurityController {

  @RequestMapping(
        value = "/login",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Connexion de l'utilisateur",
        description = "Permet la connexion de l'utilisateur")
  LoginResponse login(@Schema(
        description = "Object contenant les information de connexion") SecurityRequest request);

}
