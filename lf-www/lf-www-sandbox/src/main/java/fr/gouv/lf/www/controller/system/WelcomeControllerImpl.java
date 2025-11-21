package fr.gouv.lf.www.controller.system;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
public class WelcomeControllerImpl implements WelcomeController {

  @Override
  public String welcome(Model model) {
      return "welcome";
  }

}
