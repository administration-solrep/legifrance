package fr.gouv.lf.www.search.controller.jufi;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import fr.gouv.lf.www.search.dto.JSONResult;

/**
 * Interface d'acces au controller Ajax permettant la mise a jour de la liste des documents
 * pour le fonds "Jurisprudence financiere".
 *
 * @author Sopra-Steria.
 */
@Controller
@RequestMapping(value = "/searchJufi")
@Scope("session")
public interface SearchJufiAjaxController {

  /**
   * Methode permettant de mettre a jour la liste paginee de documents issus de la jurisprudence financiere.
   *
   * @param request Requete HTTP.
   * @param response Modele a alimenter avec les resultats de recherche.
   * @return La vue de resultats contenant les resultats de recherche.
   */
  @GetMapping(value = "/ajax")
  JSONResult getJufiResults(HttpServletRequest request, HttpServletResponse response);
}
