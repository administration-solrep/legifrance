package fr.gouv.lf.www.search.controller.cnil;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
public interface SearchCnilController {

  public String getCnilResults(HttpServletRequest request, Model model);
}
