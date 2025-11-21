package fr.gouv.lf.www.list.controller.codes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import fr.gouv.lf.www.list.dto.JSONResult;


@Controller
@RequestMapping(value = "/listeCode")
@Scope("session")
public interface ListCodeAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getCodeResults(HttpServletRequest request, HttpServletResponse response);

}
