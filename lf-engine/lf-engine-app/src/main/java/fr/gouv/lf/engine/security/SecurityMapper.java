/**
 *
 */
package fr.gouv.lf.engine.security;

import org.springframework.stereotype.Component;

import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.security.LoginResponse;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;

/**
 * @author lreignat
 *
 */
@Component
public class SecurityMapper {

  public UserRequest mapToUser(SecurityRequest request) {
      UserRequest user = new UserRequest();

      user.setEmail(request.getPrincipal());
      user.setCredentials(request.getCredentials());

      return user;
  }

  public LoginResponse mapToLoginResponse(UserResponse response) {
      LoginResponse login = new LoginResponse();

      login.setId(response.getId());
      login.setCivility(response.getCivility());
      login.setMail(response.getMail());
      login.setLastName(response.getLastName());
      login.setFirstName(response.getFirstName());
      login.setCreationDate(response.getCreationDate());
      login.setConnexionDate(response.getConnexionDate());
      login.setLastConnexionDate(response.getLastConnexionDate());

      return login;

  }
}
