package fr.gouv.lf.pipeline.injector.core.exceptions;

/**
 * Template d'exception pouvant survenir lors de la transformation d'un flowFile
 * au format ES.
 *
 * @author Sopra-Steria.
 */
public class TransformationException extends Exception {

  private static final long serialVersionUID = 1L;

  public TransformationException(String message) {
    super(message);
  }

  public TransformationException(String message, Throwable cause) {
    super(message, cause);
  }

  public TransformationException(Throwable cause) {
    super(cause);
  }
}
