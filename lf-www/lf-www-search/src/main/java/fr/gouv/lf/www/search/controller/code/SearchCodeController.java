package fr.gouv.lf.www.search.controller.code;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface SearchCodeController {

  public String getCodeResults(HttpServletRequest request, Model model);

}
