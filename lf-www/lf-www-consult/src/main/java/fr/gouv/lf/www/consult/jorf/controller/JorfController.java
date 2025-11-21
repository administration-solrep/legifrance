package fr.gouv.lf.www.consult.jorf.controller;

import java.text.ParseException;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping(value = "/jorf")
public interface JorfController {

  @GetMapping("/texte_jo/{textCid}")
  @ResponseBody
  public ModelAndView display(String textCid, HttpServletRequest request) throws ParseException;

  @GetMapping("/id/{elementId}")
  @ResponseBody
  public ModelAndView displayById(String elementId, HttpSession session, HttpServletRequest request) throws ParseException;

  @GetMapping("/article_jo/{articleId}")
  @ResponseBody
  public ModelAndView displayArticle(String articleId, HttpSession session, HttpServletRequest requestServlet);

  @GetMapping("/jo")
  @ResponseBody
  public ModelAndView displayLastJo(HttpServletRequest request) throws ParseException;

  @GetMapping(
        value = { "/jo/{year}/{month}/{day}/{number}", "/jo/{year}/{month}/{day}",
              "/jo/{year}/{month}", "/jo/{year}" })
  @ResponseBody
  public ModelAndView displayContainer(String year,
        Optional<String> month,
        Optional<String> day,
        Optional<String> number,
        Optional<Integer> page,
        Optional<Integer> pageSize,
        HttpServletRequest request)
        throws ParseException;

  @GetMapping("/jo/id/{id}")
  @ResponseBody
  public ModelAndView displayContainer(String id,
        Optional<Integer> page,
        Optional<Integer> pageSize,
        HttpServletRequest request)
        throws ParseException;

  @GetMapping("/jo/period")
  @ResponseBody
  public ModelAndView displayContainerForPeriod(@RequestParam(value = "datePubli") String period,
        Optional<Integer> page,
        Optional<Integer> pageSize,
        HttpSession session)
        throws ParseException;

  @GetMapping("/tb/year")
  @ResponseBody
  public ModelAndView displayTableForYear(@RequestParam(value = "date-start") Integer startYear,
        @RequestParam(value = "date-end") Integer endYear, HttpSession session)
        throws ParseException;

  /**
   * Methode permettant de recuperer le contenu d'un JO a partir de son idEli ou idEliAlias.
   *
   * @param textidEliOrAlias IdEli ou IdEliAlias.
   * @param request Requete HTTP.
   * @return Le contenu du JO cible.
   * @throws ParseException
   */
  @GetMapping("/redirectEliOrAliasJo/{textidEliOrAlias}")
  @ResponseBody
  public JorfTextDTO getJoCidWithEliOrAlias(String textidEliOrAlias, HttpServletRequest request) throws ParseException;

}
