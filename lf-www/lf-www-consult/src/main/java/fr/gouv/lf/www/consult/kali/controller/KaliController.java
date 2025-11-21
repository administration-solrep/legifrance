package fr.gouv.lf.www.consult.kali.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping(value = "/conv_coll")
public interface KaliController {

  @RequestMapping(value = "/id/{id}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayElementById(String id,
        @RequestParam(name = "idConteneur", required = false) String idConteneur, HttpServletRequest requestServlet)
        throws ParseException;

  @RequestMapping(value = "/article/{articleId}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayArticleById(String articleId, HttpServletRequest requestServlet);

  @RequestMapping(value = "/{idcc}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayCont(String idcc, HttpServletRequest requestServlet) throws ParseException;
}
