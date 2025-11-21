/**
 *
 */
package fr.gouv.lf.commons.core.exceptions;

import java.io.Serializable;

/**
 * Represents information details of an Exception
 *
 * @author lreignat
 *
 */
public class ExceptionDetails implements Serializable {

  private static final long serialVersionUID = 1789121047972089162L;

  private String exceptionName;
  private String exceptionMessage;
  private String causeMessage;
  private Throwable exceptionCause;

  public ExceptionDetails() {
      super();
  }

  /**
   * @return the exceptionName
   */
  public String getExceptionName() {
      return exceptionName;
  }

  /**
   * @param exceptionName
   *           the exceptionName to set
   */
  public void setExceptionName(String exceptionName) {
      this.exceptionName = exceptionName;
  }

  /**
   * @return the exceptionMessage
   */
  public String getExceptionMessage() {
      return exceptionMessage;
  }

  /**
   * @param exceptionMessage
   *           the exceptionMessage to set
   */
  public void setExceptionMessage(String exceptionMessage) {
      this.exceptionMessage = exceptionMessage;
  }

  /**
   * @return the causeMessage
   */
  public String getCauseMessage() {
      return causeMessage;
  }

  /**
   * @param causeMessage
   *           the causeMessage to set
   */
  public void setCauseMessage(String causeMessage) {
      this.causeMessage = causeMessage;
  }

  /**
   * @return the exceptionCause
   */
  public Throwable getExceptionCause() {
      return exceptionCause;
  }

  /**
   * @param exceptionCause
   *           the exceptionCause to set
   */
  public void setExceptionCause(Throwable exceptionCause) {
      this.exceptionCause = exceptionCause;
  }

}
