package fr.gouv.lf.www.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import fr.gouv.lf.www.user.constants.UserConstants;

@Controller
public class UserControllerImpl implements UserController {

  /**
   * @see fr.gouv.lf.www.user.controller.UserController#showDashboardPage(jakarta.servlet.http.HttpServletRequest, org.springframework.ui.Model)
   */
  @Override
  public String showDashboardPage(HttpServletRequest request, Model model) {
      return UserConstants.USER_DASHBOARD_VIEW;
  }

}
