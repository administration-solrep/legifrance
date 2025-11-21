package fr.gouv.lf.www.list.controller.bocc;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;

import fr.gouv.lf.www.list.dto.JSONResult;

/**
 * Interface d'acces au controller Ajax utilise pour les BOCCs.
 *
 * @author Sopra-Steria.
 */
@RestController
@RequestMapping(value = "/listeBocc")
@Scope("session")
public interface ListBoccAjaxController {

  /**
   * Methode permettant de recuperer une liste paginee de BOCC globaux, en gerant :
   * <li>La mise a jour avec les criteres de tri et de pagination.</li>
   * <li>La mise a jour avec les donnees saisies dans le datepicker.</li>
   *
   * @param request Requete HTTP contenant les nouveaux parametres de recherche / tri.
   * @param response Response HTTP
   * @return Un resultat au format {@code JSONResult} contenant la liste des BOCC recherches.
   * @throws JsonProcessingException
   */
  @GetMapping(value = "/ajax")
  JSONResult getBoccResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException;

}
