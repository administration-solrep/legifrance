package fr.gouv.lf.www.search.controller.jorf;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import fr.gouv.lf.www.search.dto.JSONResult;

@Controller
@RequestMapping(value = "/searchJorf")
@Scope("session")
public interface SearchJorfAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getJorfResults(HttpServletRequest request, HttpServletResponse response);

}
