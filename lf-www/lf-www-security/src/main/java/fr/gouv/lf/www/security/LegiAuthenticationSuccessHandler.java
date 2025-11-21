/**
 *
 */
package fr.gouv.lf.www.security;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

/**
 * @author lreignat
 *
 */
public class LegiAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler implements AuthenticationSuccessHandler{

  private static final Logger LOGGER = LoggerFactory.getLogger(LegiAuthenticationSuccessHandler.class);

  public LegiAuthenticationSuccessHandler(String defaultSuccessRedirect) {
      super(defaultSuccessRedirect);
  }

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {
      HttpSession session = request.getSession(false);
      if(session!=null) {
        session.invalidate();
      }
      request.getSession(true);
      LOGGER.debug("Authentication Succes Handler : {}", this.getClass().getSimpleName());
      super.onAuthenticationSuccess(request, response, authentication);
  }

}
