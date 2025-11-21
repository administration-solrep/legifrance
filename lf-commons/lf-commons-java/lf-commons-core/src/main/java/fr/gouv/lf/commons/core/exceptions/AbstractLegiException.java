package fr.gouv.lf.commons.core.exceptions;

public abstract class AbstractLegiException extends RuntimeException {

  public AbstractLegiException(String message) {
      super(message);
  }

  public AbstractLegiException(String message, Throwable cause) {
      super(message, cause);
  }

  private static final long serialVersionUID = 5593934891876459418L;

}
