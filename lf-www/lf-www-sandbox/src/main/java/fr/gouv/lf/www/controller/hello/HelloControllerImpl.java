package fr.gouv.lf.www.controller.hello;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
public class HelloControllerImpl implements HelloController {

  private static final String HELLO_VIEW = "views/hello";

  @Override
  public String greeting(String name,  Model model) {

    if(name==null) {
      name = "World !";
    }

    model.addAttribute("name", name);
    return HELLO_VIEW;
  }

}
