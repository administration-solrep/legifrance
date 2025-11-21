/**
 *
 */
package fr.gouv.lf.commons.core.exceptions;

/**
 * @author lreignat
 *
 */
public class WrongAuthenticationException extends AbstractLegiException {

  private static final long serialVersionUID = -5022552613768801254L;

  public WrongAuthenticationException(String message) {
      super(message);
  }

  public WrongAuthenticationException(String message, Throwable cause) {
      super(message, cause);
  }

}
