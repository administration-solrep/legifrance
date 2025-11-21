package fr.gouv.lf.www.user.authentication.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.user.dto.UserDTO;

/**
 * User
 *
 * @author lreignat
 *
 * @see UserDetailsService
 */

@Service
public class UserDetailServiceImpl implements UserDetailsService {

  @Override
  public boolean isAuthenticated(HttpSession session) {
      return session.getId() != null;
  }

  @Override
  public boolean isLogged(HttpSession session) {

      if (!isAuthenticated(session)) {
        return false;
      }

      return session.getAttribute(GlobalConstants.USER_SESSION_ATTRIBUTE) != null;
  }

  @Override
  public UserDTO getUser(HttpSession session) {
      if (!isLogged(session)) {
        return null;
      }

      return (UserDTO) session.getAttribute(GlobalConstants.USER_SESSION_ATTRIBUTE);
  }

  @Override
  public void setSessionUser(HttpSession session, UserDTO user) {
      session.setAttribute(GlobalConstants.USER_SESSION_ATTRIBUTE, user);
  }
}
