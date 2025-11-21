package fr.gouv.lf.www.search.controller.circ;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
public interface SearchCircController {

  public String getCircResults(HttpServletRequest request, Model model);
}
