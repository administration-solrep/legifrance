package fr.gouv.lf.www.search.controller.jufi;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Interface d'acces au controller permettant la recherche des documents pour le
 * fonds "Jurisprudence financiere".
 *
 * @author Sopra-Steria.
 */
public interface SearchJufiController {

  /**
   * Methode permettant de recuperer une liste paginee de documents issus de la jurisprudence financiere.
   *
   * @param request Requete HTTP.
   * @param model Modele a alimenter avec les resultats de recherche.
   * @return La vue de resultats contenant les resultats de recherche.
   */
  @GetMapping(value = "/search/jufi")
  String getJufiResults(HttpServletRequest request, Model model);
}
