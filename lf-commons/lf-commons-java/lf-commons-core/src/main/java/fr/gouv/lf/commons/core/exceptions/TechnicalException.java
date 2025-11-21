package fr.gouv.lf.commons.core.exceptions;

public class TechnicalException extends AbstractLegiException {

  /**
   *
   */
  private static final long serialVersionUID = 8169586699184727495L;

  public TechnicalException(String message) {

      super(message);

  }

  public TechnicalException(String message, Throwable cause) {

      super(message, cause);

  }

}
