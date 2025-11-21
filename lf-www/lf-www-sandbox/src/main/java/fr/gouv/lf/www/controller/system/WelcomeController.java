package fr.gouv.lf.www.controller.system;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/")
public interface WelcomeController {

  @RequestMapping("")
  public String welcome(Model model);

}
