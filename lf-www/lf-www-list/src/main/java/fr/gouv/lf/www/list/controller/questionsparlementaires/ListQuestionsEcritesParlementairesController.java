package fr.gouv.lf.www.list.controller.questionsparlementaires;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

/**
 * Interface liee au controller des questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
public interface ListQuestionsEcritesParlementairesController {

  /**
   * Methode permettant de recuperer la vue a afficher dans le cas d'une recherche sur le fonds "Questions ecrites parlementaires".
   *
   * @param request Requete HTTP.
   * @param model Modele dont l'identifiant de la vue sera a retourner.
   * @return Nom de la vue a retourner.
   */
  public String getListOfResults(HttpServletRequest request, Model model);
}
