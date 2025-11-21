package fr.gouv.lf.www.consult.legi.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping(value = "/loda")
public interface LodaController {

  @RequestMapping(value = "/texte_lc/{textId}/{date}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView display(String textId, String date, HttpServletRequest requestServlet) throws ParseException;

  @RequestMapping(value = "/texte_lc/{textId}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView display(@PathVariable(value = "textId") String textId, HttpServletRequest requestServlet) throws ParseException;

  @RequestMapping(value = "/id/{elementId}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayById(String elementId, HttpServletRequest requestServlet) throws ParseException;

  @RequestMapping(value = "/id/{elementId}/{date}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayById(String elementId, String date, HttpServletRequest requestServlet) throws ParseException;

  @RequestMapping(value = "/article_lc2/{articleId}/{date}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayArticle(String articleId, String date, HttpServletRequest requestServlet) throws ParseException;

  @RequestMapping(value = "/article_lc2/{articleId}", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayArticle(String articleId, HttpServletRequest requestServlet) throws ParseException;
}
