package fr.gouv.lf.www.search.controller.lois;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.www.search.dto.JSONResult;

@RestController
@RequestMapping(value = "/searchLois")
@Scope("session")
public interface SearchLodaAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getLawResults(HttpServletRequest request, HttpServletResponse response);

}
