package fr.gouv.lf.www.list.controller.documentadmin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;

import fr.gouv.lf.www.list.dto.JSONResult;

@RestController
@RequestMapping(value = "/listeDocadmin")
@Scope("session")
public interface ListDocAdminAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getDocAdminResults(HttpServletRequest request, HttpServletResponse response)
        throws JsonProcessingException;

}
