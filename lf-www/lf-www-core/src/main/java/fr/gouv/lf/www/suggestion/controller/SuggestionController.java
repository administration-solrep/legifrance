package fr.gouv.lf.www.suggestion.controller;

import java.io.UnsupportedEncodingException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.core.JsonProcessingException;

@Controller
@RequestMapping(value = "/suggest")
public interface SuggestionController {

  @RequestMapping(value = "/search", method = RequestMethod.GET, produces = "application/json")
  public @ResponseBody String getSearchSuggestion(HttpServletRequest request, Model model)
        throws JsonProcessingException, UnsupportedEncodingException;

  @RequestMapping(value = "/searchPdc", method = RequestMethod.GET, produces = "application/json")
  public @ResponseBody String getSearchSuggestionPdc(HttpServletRequest request, Model model)
          throws JsonProcessingException, UnsupportedEncodingException;

}
