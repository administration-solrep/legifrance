package fr.gouv.lf.www.search.controller.jorf;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface SearchJorfController {

  public String getJorfResults(HttpServletRequest request, Model model);

}
