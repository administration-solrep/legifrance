/**
 *
 */
package fr.gouv.lf.www.user.validator;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import fr.gouv.lf.www.user.dto.UserDTO;

/**
 * @author lreignat
 *
 */
@Component
public class UserValidator extends AbstractValidator {

  private static final String HTML_BREAK_LINE = "<br/>";

  @Autowired
  private MessageSource messages;

  @Autowired
  private AccountValidator accountValidator;

  /**
   * Validate the user before send to engine
   *
   * @param dto
   * @return a validation message
   */
  public boolean validate(UserDTO dto) {

      boolean userExists = validate(dto.getEmail());
      boolean checkPasswords = validatePasswords(dto.getCredentials(), dto.getConfirmation());

      return userExists && checkPasswords;
  }

  /**
   * Validate the email Return an error message if email is blank or an user account already exist
   * with this email, return blank string otherwise
   *
   * @param dto
   * @return a validation message
   */
  public boolean validate(String email) {
      boolean isValid = accountValidator.validate(email);

      if (!isValid) {
        setValidationMessage(accountValidator.getValidationMessage());
      }

      return isValid;
  }

  private boolean validatePasswords(String password, String confirmation) {

      if (StringUtils.equals(password, confirmation)) {
        return true;
      }

      StringBuilder buffer = new StringBuilder(getValidationMessage());

      String errorMessage = messages.getMessage("user.validation.passwords.wrong", null, null);

      if (buffer.length() > 0) {
        buffer.append(HTML_BREAK_LINE);
      }

      buffer.append(errorMessage);
      setValidationMessage(buffer.toString());

      return false;
  }
}
