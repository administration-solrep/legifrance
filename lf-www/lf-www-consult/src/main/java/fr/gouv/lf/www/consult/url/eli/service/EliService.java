package fr.gouv.lf.www.consult.url.eli.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Interface d'acces au service des ELI & Alias.
 *
 * @author Sopra-Steria.
 *
 */
public interface EliService {

  /**
   * Méthode permettant de recalculer l'URL et de faire la redirection vers la page souhaitee.
   *
   * @param request Requete effectuee.
   * @param response Reponse associee a la requete.
   * @return {@code false} afin de ne pas etre routee comme les autres URLs.
   * @throws IOException
   */
  boolean redirect(HttpServletRequest request, HttpServletResponse response) throws IOException ;
}
