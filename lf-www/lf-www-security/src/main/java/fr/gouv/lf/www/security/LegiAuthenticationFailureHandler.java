/**
 *
 */
package fr.gouv.lf.www.security;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;

import fr.gouv.lf.www.security.exception.LegiAuthenticationException;
import fr.gouv.lf.www.system.helper.SessionHelper;

/**
 * @author lreignat
 *
 */
public class LegiAuthenticationFailureHandler extends ExceptionMappingAuthenticationFailureHandler {

  public LegiAuthenticationFailureHandler() {
      super();

  }

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                      AuthenticationException exception) throws IOException, ServletException {

      if (exception instanceof LegiAuthenticationException) {
        LegiAuthenticationException currentException = (LegiAuthenticationException) exception;

        HttpSession session = request.getSession(true);
        session.setAttribute("PRINCIPAL_ON_ERROR", currentException.getPrincipal());
        session.setAttribute(SessionHelper.getErrorAttributeName(),
              "Le couple identifiant/mot de passe est erroné");
      }

      super.onAuthenticationFailure(request, response, exception);
  }

}
