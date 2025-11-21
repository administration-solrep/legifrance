/**
 *
 */
package fr.gouv.lf.engine.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.engine.api.controller.SecurityController;
import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;
import fr.gouv.lf.engine.api.model.response.security.LoginResponse;
import fr.gouv.lf.engine.service.SecurityService;

/**
 * @author lreignat
 *
 */
@RestController
public class SecurityControllerImpl implements SecurityController {

  @Autowired
  private SecurityService securityService;

  /**
   * @see SecurityController#login(SecurityRequest)
   */
  @Override
  public LoginResponse login(@RequestBody SecurityRequest request) {

      return securityService.loadUserDetails(request);

  }

}
