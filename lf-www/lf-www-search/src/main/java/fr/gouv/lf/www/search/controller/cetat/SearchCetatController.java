package fr.gouv.lf.www.search.controller.cetat;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

public interface SearchCetatController {

  @RequestMapping(value = "/cetat", method = RequestMethod.GET)
  public String getCetatResults(HttpServletRequest request, Model model);

}
