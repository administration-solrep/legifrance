package fr.gouv.lf.commons.core.exceptions;

public class BusinessException extends AbstractLegiException {

  /**
   *
   */
  private static final long serialVersionUID = -28730138050426591L;

  public BusinessException(String message, Throwable cause) {
      super(message, cause);
  }

  public BusinessException(String message) {
      super(message);
  }

}
