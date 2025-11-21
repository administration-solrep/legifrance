package fr.gouv.lf.www.consult.legi.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/codes")
public interface ArticleCodeController {

  @RequestMapping(value = "/article_lc/{articleId}/{date}", method = RequestMethod.GET)
  @ResponseBody
  ModelAndView displayArticleCode(String articleId, String date, HttpServletRequest request);

  @RequestMapping(value = "/article_lc/{articleId}", method = RequestMethod.GET)
  @ResponseBody
  ModelAndView displayArticleCode(String articleId, HttpServletRequest request);

}
