package fr.gouv.lf.www.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import fr.gouv.lf.www.user.constants.UserConstants;

@Controller
@RequestMapping(UserConstants.USER_URL)
public interface UserController {

  /**
   * Show user dashboard page
   *
   * @param request
   * @param model
   * @return
   */
  @RequestMapping(value = UserConstants.USER_DASHBOARD_VIEW, method = RequestMethod.GET)
  String showDashboardPage(HttpServletRequest request, Model model);

}
