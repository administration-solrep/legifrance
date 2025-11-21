package fr.gouv.lf.www.search.controller.code;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import fr.gouv.lf.www.search.dto.JSONResult;

@Controller
@RequestMapping(value = "/searchCode")
@Scope("session")
public interface SearchCodeAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getCodeResults(HttpServletRequest request, HttpServletResponse response);

}
