package fr.gouv.lf.www.consult.url.eli.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;

@Controller
@RequestMapping(value = "/eli")
public interface EliController {

  @RequestMapping(value = { "/jo/{year}/{month}/{day}/{number}" }, method = RequestMethod.GET)
  @ResponseBody
  public ModelAndView displayTextJo(@PathVariable(value = "year") String year,
      @PathVariable(value = "month") String month, @PathVariable(value = "day") String day,
      @PathVariable(value = "number") String number) throws ParseException;

  /**
   * Methode permettant de recuperer le contenu d'un JO a partir de son idEli ou
   * idEliAlias.
   *
   * @param textidEliOrAlias IdEli ou IdEliAlias.
   * @param request          Requete HTTP.
   * @return Le contenu du JO cible.
   * @throws ParseException
   */
  @GetMapping(value = "/redirectEliOrAliasJo/{textidEliOrAlias}")
  @ResponseBody
  public JorfTextDTO getJoCidWithEliOrAlias(@PathVariable(value = "textidEliOrAlias") String textidEliOrAlias,
      HttpServletRequest request) throws ParseException;

  /**
   * Methode permettant de recuperer un article a partir de son id Eli ou Alias.
   *
   * @param idEliOrAlias ID Eli ou alias.
   * @return Le contenu d'un article.
   */
  @GetMapping(value = "/getArticleWithIdEliOrAlias/{idEliOrAlias}")
  @ResponseBody
  public GetArticleResponse getArticleWithIdEliOrAlias(@PathVariable(value = "idEliOrAlias") String idEliOrAlias);
}
