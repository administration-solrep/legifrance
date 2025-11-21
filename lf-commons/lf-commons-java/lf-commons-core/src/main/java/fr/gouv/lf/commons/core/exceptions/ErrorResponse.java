package fr.gouv.lf.commons.core.exceptions;

import java.io.Serializable;
import java.sql.Timestamp;

public class ErrorResponse implements Serializable {

  private static final long serialVersionUID = 8684953189612220641L;
  private Timestamp timestamp;
  private int error;
  private String status;
  private String message;
  private String errorCode;
  private ExceptionDetails exception;

  public ErrorResponse() {
      super();
  }

  public ErrorResponse(Timestamp timestamp, int error, String status, String message) {
      super();
      this.timestamp = timestamp;
      this.error = error;
      this.status = status;
      this.message = message;
  }

  public Timestamp getTimestamp() {
      return timestamp;
  }

  public void setTimestamp(Timestamp timestamp) {
      this.timestamp = timestamp;
  }

  public int getError() {
      return error;
  }

  public void setError(int error) {
      this.error = error;
  }

  public String getStatus() {
      return status;
  }

  public void setStatus(String status) {
      this.status = status;
  }

  public String getMessage() {
      return message;
  }

  public void setMessage(String message) {
      this.message = message;
  }

  /**
   * @return the ex
   */
  public ExceptionDetails getExceptionDetails() {
      return exception;
  }

  /**
   * @param ex
   *           the ex to set
   */
  public void setExceptionDetails(ExceptionDetails details) {
      this.exception = details;
  }

  /**
   * @return the errorCode
   */
  public String getErrorCode() {
      return errorCode;
  }

  /**
   * @param errorCode
   *           the errorCode to set
   */
  public void setErrorCode(String errorCode) {
      this.errorCode = errorCode;
  }

}
