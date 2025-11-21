/**
 *
 */
package fr.gouv.lf.www.security;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

/**
 * @author lreignat
 *
 */
public class LegiLogoutSuccessHandler implements LogoutSuccessHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegiLogoutSuccessHandler.class);

  /* (non-Javadoc)
   * @see org.springframework.security.web.authentication.logout.LogoutSuccessHandler#onLogoutSuccess(javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpServletResponse, org.springframework.security.core.Authentication)
   */
  @Override
  public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                              Authentication authentication) throws IOException, ServletException {

      LOGGER.debug("Logout Succes Handler : {}", this.getClass().getSimpleName());

  }

}
