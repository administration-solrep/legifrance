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
 * Interface d'acces au controller utilise pour la mise a jour de la liste paginee des textes unitaires des BOCCs.
 *
 * @author Sopra-Steria.
 */
@RestController
@RequestMapping(value = "/listeBocctexts")
@Scope("session")
public interface ListBoccTextsAjaxController {

  /**
   * Methode permettant la mise a jour de la liste paginee des textes unitaires des BOCCs, en gerant :
   * <li>La mise a jour avec les criteres de tri et de pagination.</li>
   * <li>La mise a jour avec les donnees saisies dans les facettes.</li>
   *
   * @param request Requete HTTP.
   * @param response Reponse HTTP.
   * @return Un resultat au format {@code JSONResult} contenant la liste paginee mise a jour des textes unitaires des BOCCs.
   * @throws JsonProcessingException
   */
  @GetMapping(value = "/ajax")
  JSONResult getBoccTextsResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException;


}
