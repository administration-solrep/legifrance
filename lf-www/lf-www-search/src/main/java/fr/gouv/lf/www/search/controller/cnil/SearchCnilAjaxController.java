package fr.gouv.lf.www.search.controller.cnil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import fr.gouv.lf.www.search.dto.JSONResult;

@Controller
@RequestMapping(value = "/searchCnil")
//@Scope("session")
public interface SearchCnilAjaxController {

  /**
   * Methode permettant de mettre a jour la liste des documents CNIL.
   *
   * @param request Requete HTTP contenant les parametres de recherche.
   * @param response Reponse.
   * @return La liste des documents CNIL mise a jour.
   */
  @GetMapping(value = "/ajax")
  public JSONResult getCnilResults(HttpServletRequest request, HttpServletResponse response);

}
