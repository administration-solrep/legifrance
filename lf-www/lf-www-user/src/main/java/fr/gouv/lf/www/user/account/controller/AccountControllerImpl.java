package fr.gouv.lf.www.user.account.controller;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.system.helper.SessionHelper;
import fr.gouv.lf.www.user.account.service.UserAccountService;
import fr.gouv.lf.www.user.constants.AccountConstants;
import fr.gouv.lf.www.user.dto.UserDTO;
import fr.gouv.lf.www.user.dto.UserDTOFactory;
import fr.gouv.lf.www.user.validator.UserValidator;

/**
 * Home controller implementation for user account
 *
 * @author lreignat
 *
 */
@Controller
public class AccountControllerImpl extends AbstractAccountMenuController {
  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  private static final String USER_ATTRIBUTE_NAME = "user";

  @Autowired
  private UserAccountService accountService;

  @Autowired
  private UserValidator userValidator;

  private static final Logger LOGGER = LoggerFactory.getLogger(AccountControllerImpl.class);

  /**
   * @see AccountController#showHomePage(HttpServletRequest, Model)
   */
  @Override
  public String showHomePage(HttpServletRequest request, Model model) {
      super.init(request, model);
      SessionHelper.fillModel(request, model, externalUrl);
      return AccountConstants.ACCOUNT_VIEW;
  }

  /**
   * @see AccountController#showCreateAccount(HttpServletRequest, Model)
   */
  @Override
  public String showCreateAccount(HttpServletRequest request, Model model) {
      SessionHelper.fillModel(request, model, externalUrl);

      if (!model.containsAttribute(GlobalConstants.USER_SESSION_ATTRIBUTE)) {
        model.addAttribute(GlobalConstants.USER_SESSION_ATTRIBUTE, new UserDTO());
      }
      return AccountConstants.ACCOUNT_CREATION_VIEW;
  }

  /**
   * @see AccountController#showActivation(HttpServletRequest, Model)
   */
  @Override
  public String showActivation(HttpServletRequest request, Model model) {
      SessionHelper.fillModel(request, model, externalUrl);
      return AccountConstants.ACCOUNT_ACTIVATION_VIEW;
  }

  /**
   * @see AccountController#validAccountEmail(HttpServletRequest, Model)
   */
  @Override
  public String validAccountEmail(HttpServletRequest request, Model model) {
      LOGGER.debug("Current email : {}", request.getParameter("emailForCreation"));

      String email = request.getParameter("emailForCreation");

      Map<String, Object> sessionModel = SessionHelper.getLegiRequestModel(request, externalUrl);

      // Check user exists
      if (!userValidator.validate(email)) {
        sessionModel.put("mail", email);
        SessionHelper.addErrorMessage(request, userValidator.getValidationMessage());
        return GlobalConstants.REDIRECT + AccountConstants.ACCOUNT_URL;
      }

      sessionModel.put(GlobalConstants.USER_SESSION_ATTRIBUTE, new UserDTO(email));

      return GlobalConstants.REDIRECT + AccountConstants.ACCOUNT_CREATION_URL;
  }

  /**
   * @see AccountController#createUser(HttpServletRequest, Model)
   */
  @Override
  public String createUser(HttpServletRequest request, Model model) {
      UserDTO dto = new UserDTO(request);
      Map<String, Object> sessionModel = SessionHelper.getLegiRequestModel(request, externalUrl);

      sessionModel.put(USER_ATTRIBUTE_NAME, dto);

      if (!userValidator.validate(dto)) {
        dto.invalidPassword();
        sessionModel.put(SessionHelper.getErrorAttributeName(),
              userValidator.getValidationMessage());
        return GlobalConstants.REDIRECT + AccountConstants.ACCOUNT_CREATION_VIEW;
      }

      accountService.createUser(UserDTOFactory.buildRequest(dto));

      return GlobalConstants.REDIRECT + AccountConstants.ACCOUNT_ACTIVATION_VIEW;
  }
}
