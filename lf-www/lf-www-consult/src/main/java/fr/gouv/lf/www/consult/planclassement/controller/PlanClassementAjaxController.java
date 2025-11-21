package fr.gouv.lf.www.consult.planclassement.controller;

import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

@RestController
@RequestMapping(value = "/planclassement")
@Scope("session")
public interface PlanClassementAjaxController {

  @RequestMapping(value = "/niveau", method = RequestMethod.GET)
  public JSONResult getPlanClassement(HttpServletRequest request, HttpServletResponse response) throws ParseException;

}
