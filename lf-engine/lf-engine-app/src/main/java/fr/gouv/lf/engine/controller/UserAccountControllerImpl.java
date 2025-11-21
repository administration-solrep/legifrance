/**
 *
 */
package fr.gouv.lf.engine.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.engine.api.controller.UserAccountController;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import fr.gouv.lf.engine.service.UserAccountService;

/**
 * Default implementation of {@code UserAccountController}
 *
 * @author lreignat
 *
 */
@RestController
public class UserAccountControllerImpl implements UserAccountController {

  @Autowired
  private UserAccountService userService;

  @Override
  public UserResponse getUser(@RequestBody UserRequest request) {
      EngineValidate.notNull(request);
      EngineValidate.notBlank(request.getId(), ValidationProperties.REQUEST_FIELD_BLANK,
            "L'identifiant de l'utilisateur");

      return userService.getUser(request);
  }

  /**
   *
   *
   * @see fr.gouv.lf.engine.api.controller.UserAccountController#searchUserByEmail(java.lang.String)
   */
  @Override
  public UserResponse searchUserByMail(@RequestBody UserRequest request) {
      EngineValidate.notNull(request, ValidationProperties.REQUEST_NULL);
      EngineValidate.notBlank(request.getEmail(), ValidationProperties.REQUEST_FIELD_BLANK,
            "Le couriel de l'utilisateur");
      return userService.searchUserByMail(request);
  }

  /**
   * @see fr.gouv.lf.engine.api.controller.UserAccountController#createUser(java.lang.String)
   */
  @Override
  public UserResponse createUser(@RequestBody UserRequest request) {
      EngineValidate.notNull(request);
      EngineValidate.notBlank(request.getEmail(), ValidationProperties.REQUEST_FIELD_BLANK,
            "Le couriel de l'utilisateur");
      EngineValidate.notBlank(request.getCredentials(), ValidationProperties.REQUEST_FIELD_BLANK,
            "Le mot de passe de l'utilisateur");

      return userService.createUser(request);
  }
}
