package fr.gouv.lf.www.home;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/")
public interface WelcomeController {

  @RequestMapping("")
  public String welcome(HttpServletRequest request, Model model);

}
