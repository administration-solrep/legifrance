package fr.gouv.lf.www.consult.summary.service;

import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

/**
 * Interface d'acces aux services permettant la construction du sommaire pour :
 * <li>Un code</li>
 * <li>Un texte consolide</li>
 * <li>Un texte JORF</li>
 * <li>Un texte de convention collective</li>
 *
 * @author Sopra-Steria.
 *
 * @param <T> {@link TextDTO} ou {@link JorfTextDTO} ou {@link KaliTextDTO}
 */
public interface IBuildSummaryService<T> {

  /**
   * Implementation par defaut de la methode permettant de generer le sommaire pour :
   * <li>Un code</li>
   * <li>Un texte consolide</li>
   * <li>Un texte JORF</li>
   * <li>Un texte de convention collective</li>
   *
   * <p>Les methodes utilisees disposent d'une implementation specifique en fonction des cas.</p>
   *
   * @param request Requete HTTP.
   * @param response Repnse faite.
   * @return Resultat contenant le sommaire genere.
   */
  default JSONResult buildSummary(HttpServletRequest request, HttpServletResponse response) {
    JSONResult jsonResult = new JSONResult();
    // Recuperation de l'ensemble des parametres de la requete.
    Map<String, String[]> params = request.getParameterMap();
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    if (!params.isEmpty()) {
      // Recuperation du DTO associe, via appel a l'engine.
      T dto = getDTO(params);
      if(dto != null) {
        // Generation du contenu HTML, alimentation de contexte Thymeleaf et valorisation
        // du JSONResult pour traitement par la vue.
        updateJSONResult(jsonResult, dto, generateHtmlContent(thymeleafContext, dto, params));
      }
    }
    return jsonResult;
  }

  /**
   * Methode permettant de recuperer des donnees et de construire le DTO associe
   * a partir de parametres presents dans la requete HTTP.
   *
   * @param params Parametres presents dans la requete HTTP.
   * @return Le DTO contenant les donnees recherchees.
   */
  T getDTO(Map<String, String[]> params);

  /**
   * Methode permettant de generer le contenu HTML d'une page
   * a partir du contexte Thymeleaf associe.
   *
   * @param thymeleafContext Contexte Thymeleaf associe.
   * @param dto Objet contenant les donnees.
   * @param params Parametres presents dans la requete HTTP.
   * @return Contenu HTML de la page cible.
   */
  String generateHtmlContent(WebContext thymeleafContext, T dto, Map<String, String[]> params);

  /**
   * Methode permettant de generer et alimenter le contexte Thymeleaf.
   *
   * @param dto Objet contenant les donnees.
   * @param thymeleafContext Contexte Thymeleaf associe.
   * @param params Parametres presents dans la requete HTTP.
   * @return Le contexte Thymeleaf alimente.
   */
  WebContext getThymeleafContext(T dto, WebContext thymeleafContext, Map<String, String[]> params);

  /**
   * Methode permettant de recuperer la reference du fragment Thymeleaf
   * a utiliser afin de generer la page HTML.
   *
   * @return La reference du fragment Thymeleaf a utiliser.
   */
  String getFragment(Map<String, String[]> params);

  /**
   * Methode permettant de peupler l'objet de retour {@link JSONResult}.
   *
   * @param jsonResult Objet portant les resultats.
   * @param dto Objet contenant les donnees.
   * @param htmlContent Contenu HTML de la page cible.
   */
  void updateJSONResult(JSONResult jsonResult, T dto, String htmlContent);

}
