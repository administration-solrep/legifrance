package fr.gouv.lf.pipeline.injector.core.exceptions;

/**
 * Exception dans le mode delta
 * @author bflores
 *
 */
public class DeltaModeException extends Exception {

  private static final long serialVersionUID = 1L;

  /**
   * Constructeur avec un message
   * @param message
   */
  public DeltaModeException(String message) {
      super(message);
  }

  /**
   * Constructeur
   * @param message
   * @param cause
   */
  public DeltaModeException(String message, Throwable cause) {
      super(message, cause);
  }

  /**
   * Constructeur
   * @param cause
   */
  public DeltaModeException(Throwable cause) {
      super( cause);
  }
}
