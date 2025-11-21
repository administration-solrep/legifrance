package fr.gouv.lf.www.list.controller.legislature;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

public interface ListLegislatureController {

  @RequestMapping(value = "/liste/legislatures", method = RequestMethod.GET)
  String getListResults(HttpServletRequest request, Model model);

}
