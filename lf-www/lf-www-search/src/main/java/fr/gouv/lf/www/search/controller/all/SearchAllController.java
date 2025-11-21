package fr.gouv.lf.www.search.controller.all;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
@Scope("session")
public interface SearchAllController {

  public String getAllResults(HttpServletRequest request, Model model);

}
