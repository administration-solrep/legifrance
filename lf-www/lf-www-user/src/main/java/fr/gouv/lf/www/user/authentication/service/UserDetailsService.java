package fr.gouv.lf.www.user.authentication.service;

import fr.gouv.lf.www.user.dto.UserDTO;
import jakarta.servlet.http.HttpSession;

/**
 * User authentication details service.
 *
 * Use for determine the state of the user in the application
 * @author lreignat
 *
 */
public interface UserDetailsService {


  boolean isAuthenticated(HttpSession session);

  boolean isLogged(HttpSession session);

  public UserDTO getUser(HttpSession session);

  void setSessionUser(HttpSession session, UserDTO user);

}
