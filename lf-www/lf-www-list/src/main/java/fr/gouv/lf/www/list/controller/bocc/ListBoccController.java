package fr.gouv.lf.www.list.controller.bocc;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Interface d'acces au controller utilise pour la recuperation paginee des textes globaux des BOCCs.
 *
 * @author Sopra-Steria.
 */
@Controller
@RequestMapping(value = "/liste/bocc")
public interface ListBoccController {

  /**
   * Methode permettant de recuperer une liste paginee de textes globaux de BOCC.
   *
   * @param request Requete HTTP.
   * @param model Modele a alimenter et a retourner.
   * @return Une liste paginee de textes globaux de BOCC.
   */
  @GetMapping(value = StringUtils.EMPTY)
  String getListOfResults(HttpServletRequest request, Model model);

}
