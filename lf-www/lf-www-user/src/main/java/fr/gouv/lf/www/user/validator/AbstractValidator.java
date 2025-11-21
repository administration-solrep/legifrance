/**
 *
 */
package fr.gouv.lf.www.user.validator;

/**
 * @author lreignat
 *
 */
public abstract class AbstractValidator implements Validator {

  private String validationMessage = "";

  @Override
  public String getValidationMessage() {
      return validationMessage;
  }

  @Override
  public void setValidationMessage(String message) {
      validationMessage = message;
  }

}
