package fr.gouv.lf.www.search.controller.acco;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
public interface SearchAccoController {

  public String getAccoResults(HttpServletRequest request, Model model);
}
