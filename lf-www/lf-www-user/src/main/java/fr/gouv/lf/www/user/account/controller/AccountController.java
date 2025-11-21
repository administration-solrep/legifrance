package fr.gouv.lf.www.user.account.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.user.constants.AccountConstants;

@Controller
@RequestMapping(value = AccountConstants.ACCOUNT_VIEW)
public interface AccountController {

  /**
   * Show account home page
   *
   * This page permit the connection or the creation
   *
   * @param request
   * @param model
   * @return
   */
  @RequestMapping(value = GlobalConstants.EMPTY_VIEW, method = RequestMethod.GET)
  String showHomePage(HttpServletRequest request, Model model);

  /**
   * Show account create form
   *
   * @param request
   * @param model
   * @return
   */
  @RequestMapping(value = AccountConstants.ACCOUNT_CREATION_VIEW, method = RequestMethod.GET)
  String showCreateAccount(HttpServletRequest request, Model model);

  /**
   * Process creation of new account
   *
   * @param request
   * @param model
   * @return
   */
  @RequestMapping(value = AccountConstants.ACCOUNT_CREATION_VIEW, method = RequestMethod.POST)
  String validAccountEmail(HttpServletRequest request, Model model);

  /**
   * Show account activation page
   *
   * @param request
   * @param model
   * @return
   */
  @RequestMapping(value = AccountConstants.ACCOUNT_ACTIVATION_VIEW, method = RequestMethod.GET)
  String showActivation(HttpServletRequest request, Model model);

  /**
   * Process account activation
   *
   * @param request
   * @param model
   * @return
   */
  @RequestMapping(value = AccountConstants.ACCOUNT_ACTIVATION_VIEW, method = RequestMethod.POST)
  String createUser(HttpServletRequest request, Model model);
}
