package fr.gouv.lf.www.search.controller.advanced;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.ModelAndView;

@Controller
public interface AdvancedSearchController {

  public ModelAndView displaySearch(HttpServletRequest request, HttpServletResponse response);

}
