package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Entry point for processing UserAccount
 *
 * @author lreignat
 *
 */
@RestController
@RequestMapping("/user")
@Tag(name = EngineControllerConstants.USER_CONTROLLER)
public interface UserAccountController {

  @RequestMapping(
        value = "/get",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Retrouve l'utilisateur par son id ",
    description = "Retourne l'utilisateur correspondant à l'id fournit")
  UserResponse getUser(@Schema(
        description = "Requête de recherche, le champ id est obligatoire") UserRequest request);

  /**
   * Search {@code User} with the parameter email
   *
   * @param request
   * @return found {@code User} if exists, {@code null} otherwise.
   */
  @RequestMapping(
        value = "/searchByMail",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Recherche utilisateur",
    description = "Recherche une utilisateur par rapport à son mail")
  UserResponse searchUserByMail(
        @Schema(description = "Le champ mail est obligatoire") UserRequest request);

  /**
   * Create a non valid {@code User} with just an email
   *
   * @param request
   * @return the new created {@code User}
   */
  @RequestMapping(
        value = "/createUser",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Création de l'utilisateur",
    description = "Créer un utilisateur")
  UserResponse createUser(@Schema(description = "Utilisateur à créer") UserRequest request);
}
