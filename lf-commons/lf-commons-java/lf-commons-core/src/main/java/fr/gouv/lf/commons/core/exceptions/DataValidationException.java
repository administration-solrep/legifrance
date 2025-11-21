package fr.gouv.lf.commons.core.exceptions;

public class DataValidationException extends AbstractLegiException {

  private static final long serialVersionUID = 1L;

  public DataValidationException(String message) {
      super(message);
  }

  public DataValidationException(String message, Throwable cause) {
      super(message, cause);
  }

}
