package fr.gouv.lf.www.search.controller.constit;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface SearchConstitController {

  public String getConstitResults(HttpServletRequest request, Model model);
}
