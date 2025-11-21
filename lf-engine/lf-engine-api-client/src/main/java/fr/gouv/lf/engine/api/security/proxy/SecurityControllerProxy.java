/**
 *
 */
package fr.gouv.lf.engine.api.security.proxy;

import java.net.URI;

import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.controller.SecurityController;
import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;
import fr.gouv.lf.engine.api.model.response.security.LoginResponse;
import jakarta.ws.rs.core.MediaType;

/**
 * @author lreignat
 *
 */
public class SecurityControllerProxy extends AbstractRestProxy implements SecurityController {

  public static final String SERVICE_NAME = "security";
  public static final String LOGIN_METHOD_NAME = "login";

  public SecurityControllerProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public SecurityControllerProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public LoginResponse login(SecurityRequest request) {
      return this.doPost(LOGIN_METHOD_NAME, null, MediaType.APPLICATION_JSON_TYPE, request, MediaType.APPLICATION_JSON_TYPE, LoginResponse.class);
  }

}
