package fr.gouv.lf.commons.core.exceptions;

public class LegiFileUnauthorizedExcpetion extends TechnicalException {

  /**
   *
   */
  private static final long serialVersionUID = -8183122515883003338L;

  public LegiFileUnauthorizedExcpetion(String message) {

      super(message);

  }

  public LegiFileUnauthorizedExcpetion(String message, Throwable cause) {

      super(message, cause);

  }

}
