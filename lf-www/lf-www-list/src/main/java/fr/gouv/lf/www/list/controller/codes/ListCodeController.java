package fr.gouv.lf.www.list.controller.codes;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

public interface ListCodeController {

  public String getListResults(HttpServletRequest request, Model model);

}
