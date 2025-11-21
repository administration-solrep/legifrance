package fr.gouv.lf.www.list.controller.loda;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.www.list.dto.JSONResult;


@RestController
@RequestMapping(value = "/listeLois")
@Scope("session")
public interface ListLodaAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getLawResults(HttpServletRequest request, HttpServletResponse response);

}
