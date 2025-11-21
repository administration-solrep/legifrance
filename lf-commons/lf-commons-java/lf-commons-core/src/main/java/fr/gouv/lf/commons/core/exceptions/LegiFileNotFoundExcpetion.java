/**
 *
 */
package fr.gouv.lf.commons.core.exceptions;

/**
 * @author slefevre
 *
 */
public class LegiFileNotFoundExcpetion extends TechnicalException {


  /**
   *
   */
  private static final long serialVersionUID = -8183122515883003338L;

  public LegiFileNotFoundExcpetion(String message) {

      super(message);

  }

  public LegiFileNotFoundExcpetion(String message, Throwable cause) {

      super(message, cause);

  }

}
