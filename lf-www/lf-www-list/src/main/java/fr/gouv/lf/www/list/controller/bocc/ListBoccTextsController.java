package fr.gouv.lf.www.list.controller.bocc;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Interface d'acces au controller utilise pour la recuperation paginee des textes unitaires des BOCCs.
 *
 * @author Sopra-Steria.
 */
@Controller
@RequestMapping(value = "/liste/boccTexts")
public interface ListBoccTextsController {

  /**
   * Methode permettant de recuperer une liste paginee de textes unitaires de BOCC.
   *
   * @param id Identifiant (champs ES {@code idTechInjection}) du BOCC global.
   * @param request Requete HTTP.
   * @param model Modele a alimenter et a retourner.
   * @param response Response HTTP.
   * @return Une liste paginee de textes unitaires de BOCC.
   */
  @GetMapping(value = StringUtils.EMPTY)
  String getTextsOfBocc(@RequestParam(name = "id") String id, HttpServletRequest request, Model model, HttpServletResponse response);
}
