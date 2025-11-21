package fr.gouv.lf.www.consult.legi.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping(value = "/codes")
public interface CodesController {

  @RequestMapping(value = "/texte_lc/{textId}/{date}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView display(String textId, String date, HttpServletRequest requestServlet);

  @RequestMapping(value = "/texte_lc/{textId}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView display(String textId, HttpServletRequest requestServlet) throws ParseException;
}
