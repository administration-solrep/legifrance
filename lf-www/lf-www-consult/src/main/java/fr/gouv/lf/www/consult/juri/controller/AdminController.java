package fr.gouv.lf.www.consult.juri.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping(value = "/ceta")
public interface AdminController {


  @RequestMapping(value = "/id/{elementId}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayById(String elementId, HttpServletRequest requestServlet ) throws ParseException;

  @RequestMapping(value = "/planclassement", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayPlanClassement(HttpServletRequest requestServlet) throws ParseException;

}
