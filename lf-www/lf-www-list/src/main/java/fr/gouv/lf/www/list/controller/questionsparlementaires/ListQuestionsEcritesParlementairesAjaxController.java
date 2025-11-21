package fr.gouv.lf.www.list.controller.questionsparlementaires;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;

import fr.gouv.lf.www.list.dto.JSONResult;

/**
 * Interface d'acces au controller AJAX utilise pour les questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
@RestController
@RequestMapping(value = "/listeQuestionsecritesparlementaires")
@Scope("session")
public interface ListQuestionsEcritesParlementairesAjaxController {

  /**
   * Methode permettant de recuperer une liste de questions ecrites parlementaires avec des parametres de recherche ou de tri mis a jour.
   *
   * @param request Requete HTTP contenant les nouveaux parametres de recherche / tri.
   * @param response Response HTTP
   * @return Un resultat au format {@code JSONResult} contenant la liste des questions ecrites parlementaires recherches.
   * @throws JsonProcessingException
   */
  @GetMapping(value = "/ajax")
  public JSONResult getQuestionParlementaireResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException;
}
