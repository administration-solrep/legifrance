package fr.gouv.lf.www.search.controller.acco;

import java.io.UnsupportedEncodingException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.fasterxml.jackson.core.JsonProcessingException;

import fr.gouv.lf.www.search.dto.JSONResult;

@Controller
@RequestMapping(value = "/searchAcco")
public interface SearchAccoAjaxController {

  @RequestMapping(value = "/ajax", method = RequestMethod.GET)
  public JSONResult getAccoResults(HttpServletRequest request, HttpServletResponse response);

  @RequestMapping(value = "/siret", method = RequestMethod.GET)
  public String getSiret(HttpServletRequest request, HttpServletResponse response)
        throws JsonProcessingException, UnsupportedEncodingException ;

}
