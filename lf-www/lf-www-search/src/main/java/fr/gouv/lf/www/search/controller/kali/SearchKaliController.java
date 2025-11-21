package fr.gouv.lf.www.search.controller.kali;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface SearchKaliController {

  public String getKaliResults(HttpServletRequest request, Model model);
}
