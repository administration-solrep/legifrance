/**
 *
 */
package fr.gouv.lf.commons.core.exceptions;

/**
 * @author lreignat
 *
 */
public class EngineUnavailableException extends TechnicalException {

  /**
   *
   */
  private static final long serialVersionUID = 3107463448338275051L;

  public EngineUnavailableException(String message) {

      super(message);

  }

  public EngineUnavailableException(String message, Throwable cause) {

      super(message, cause);

  }

}
