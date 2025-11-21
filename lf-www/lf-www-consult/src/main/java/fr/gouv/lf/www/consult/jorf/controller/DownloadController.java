package fr.gouv.lf.www.consult.jorf.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.text.ParseException;

@Controller
@RequestMapping(value = "/download")
public interface DownloadController {

  @RequestMapping(value = "/securePrint", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayDocument(HttpServletRequest request, HttpServletResponse response)
        throws ParseException;

  @RequestMapping(value = "/pdf", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayPdfDocument(HttpServletRequest request, HttpServletResponse response)
        throws ParseException;

  @RequestMapping(value = "/pdf/circ", method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayCirculairePdf(HttpServletRequest request, HttpServletResponse response)
        throws ParseException;

  @RequestMapping(value = "/acco/{id}", method = RequestMethod.GET)
  public void downloadAcco(@PathVariable("id") String id, HttpServletResponse response);

  /**
   * Methode permettant d'afficher le PDF d'un debat parlementaire.
   *
   * @param request Requete HTTP.
   * @param response Reponse HTTP.
   * @return L'affichage du PDF lie au debat parlementaire cible.
   */
  @GetMapping(value = "/pdf/debat")
  @ResponseBody
  public ModelAndView displayDebatPdf(HttpServletRequest request, HttpServletResponse response);

  /**
   * Methode permettant d'afficher le PDF d'une question ecrite parlementaire.
   *
   * @param request Requete HTTP.
   * @param response Reponse HTTP.
   * @return L'affichage du PDF lie a une question ecrite parlementaire cible.
   */
  @GetMapping(value = "/pdf/questionEcrite")
  @ResponseBody
  public ModelAndView displayQuestionEcritePdf(HttpServletRequest request, HttpServletResponse response);

  /**
   * Methode permettant d'afficher le PDF d'un accords de branche et conventions collectives.
   *
   * @param request Requete HTTP.
   * @param response Reponse HTTP.
   * @return L'affichage du PDF lie a l'accords de branche et conventions collectives cible.
   */
  @GetMapping(value = "/pdf/idcc")
  @ResponseBody
  public ModelAndView displayIdccPdf(HttpServletRequest request, HttpServletResponse response);

  /**
   * @param request
   * @param response
   * @return
   */
  @GetMapping(value = "/pdf/bocc")
  @ResponseBody
  public ModelAndView displayBoccPdf(HttpServletRequest request, HttpServletResponse response);

  /**
   *
   * @param request
   * @param response
   * @return
   */
  @GetMapping(value = "/pdf/legiOrKali")
  @ResponseBody
  ModelAndView displayLegiOrKaliPdf(HttpServletRequest request, HttpServletResponse response);
}
