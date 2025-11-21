/**
 *
 */
package fr.gouv.lf.www.security.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * @author lreignat
 *
 */
public class LegiAuthenticationException extends AuthenticationException {

  private static final long serialVersionUID = 9159875028413496829L;

  private final String principal;

  public LegiAuthenticationException(String message, String principal, Throwable cause) {
      super(message, cause);
      this.principal = principal;
  }

  public LegiAuthenticationException(String message, String principal) {
      super(message);
      this.principal = principal;
  }

  /**
   * @return the principal
   */
  public String getPrincipal() {
      return principal;
  }
}
