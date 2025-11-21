/**
 *
 */
package fr.gouv.lf.www.user.validator;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.www.user.account.service.UserAccountService;
import fr.gouv.lf.www.user.dto.UserDTO;
import fr.gouv.lf.www.user.dto.UserDTOFactory;

/**
 * Validate user account
 * This class test if the account identified by an email
 * already exist.
 *
 * @author lreignat
 *
 */
@Component
public class AccountValidator extends AbstractValidator {

  @Autowired
  private MessageSource messages;

  @Autowired
  private UserAccountService userAccountService;

  /**
   * Return an error message when {@code User} with parameter email exist, null otherwise. This
   * method return an another error message if the parameter email {@code String} is null or empty
   *
   * @param email
   *           must neither be null nor empty
   * @return
   */
  public boolean validate(String email) {

    if (StringUtils.isBlank(email)) {
        setValidationMessage(messages.getMessage("user.validation.email.required", null, null));
        return false;
      }

      UserRequest user = UserDTOFactory.buildUserSearchUserByMailRequest(email);
      UserDTO result = userAccountService.getUserIfExists(user);

      if (result != null) {
        String titleMessage = messages.getMessage("user.password.forgotten", null, null);

        setValidationMessage(messages.getMessage("user.validation.email.exist",
              ArrayUtils.toArray(result.getEmail(), titleMessage), null));

        return false;
      }

      return true;
  }
}
