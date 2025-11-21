/**
 *
 */
package fr.gouv.lf.commons.core.exceptions;

/**
 * @author lreignat
 *
 */
public class ValidationException extends AbstractLegiException {

  private static final long serialVersionUID = -9168151929070676616L;

  private final String validationCode;

  /**
   * Constructs a new {@code ValidationException} exception with the specified detail message
   *
   * @param message
   * @see AbstractLegiException
   */
  public ValidationException(String message, String validationCode) {
      super(message);
      this.validationCode = validationCode;
  }

  /**
   * Constructs a new {@code ValidationException} exception with the specified detail message and
   * cause
   *
   * @param message
   * @param cause
   * @see AbstractLegiException
   */
  public ValidationException(String message, String validationCode, Throwable cause) {
      super(message, cause);
      this.validationCode = validationCode;
  }

  /**
   * @return the validationCode
   */
  public String getValidationCode() {
      return validationCode;
  }
}
