package fr.gouv.lf.www.list.controller.idcc;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.www.list.dto.JSONResult;

@RestController
@RequestMapping(value = "/listeIdcc")
@Scope("session")
public interface ListIDCCAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getIDCCResults(HttpServletRequest request, HttpServletResponse response);

}
