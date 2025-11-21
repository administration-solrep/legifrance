package fr.gouv.lf.www.search.controller.juri;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface SearchJuriController {

  public String getJuriResults(HttpServletRequest request, Model model);
}
