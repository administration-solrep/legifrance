package fr.gouv.lf.www.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

/**
 * Intercepteur Spring MVC qui ajoute l'attribut 'canCopyText' au ModelAndView
 * en fonction de l'URL de la requête. Cet intercepteur examine l'URI de la
 * requête et détermine si le bouton de copie doit être affiché sur la page
 * en comparant l'URI à une liste de motifs d'inclusion et d'exclusion.
 * L'attribut 'canCopyText' (de type boolean) est ensuite ajouté au modèle,
 * permettant aux vues (par exemple, les templates Thymeleaf) de décider
 * d'afficher ou non le bouton de copie.
 */
@Component
public class CanCopyTextInterceptor implements HandlerInterceptor {

  /** Liste des motifs d'URL pour lesquels le bouton de copie doit être affiché (canCopyText = true) */
  private final List<String> includePatterns = List.of(
    "/codes/section_lc/",
    "/codes/article_lc/",
    "/codes/id/",
    "/conv_coll/id/KALITEXT",
    "/conv_coll/id/KALISCTA",
    "/conv_coll/id/KALIARTI",
    "/conv_coll/article/",
    "/loda/article_lc/",
    "/loda/id/",
    "/loda/texte_lc/",
    "/jorf/article_jo/",
    "/jorf/id/JORFTEXT",
    "/juri/",
    "/cons/",
    "/ceta/",
    "/cnil/",
    "/jufi/"
  );

  /** Liste des motifs d'URL pour lesquels le bouton de copie ne doit PAS être affiché (canCopyText = false),
   * même s'ils correspondent à un motif d'inclusion. L'exclusion a la priorité.*/
  private final List<String> excludePatterns = List.of(
    "/codes/id/LEGITEXT"
  );

  /**
   * Cette méthode est appelée après l'exécution du gestionnaire de requêtes (contrôleur),
   * mais avant que la vue ne soit rendue au client. Nous l'utilisons pour ajouter
   * l'attribut 'canCopyText' au ModelAndView en fonction de l'URL de la requête.
   *
   * @param request      la requête HTTP actuelle
   * @param response     la réponse HTTP actuelle
   * @param handler      le gestionnaire (contrôleur) qui a traité la requête
   * @param modelAndView le ModelAndView retourné par le gestionnaire (peut être null)
   */
  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {
    // En cas de redirection (RedirectView) le calcul de l'attribut canCopyText
    // et fait lors de la seconde requête qui construit réellement la vue.
    // N.B. : Depuis Java 16 instanceof ne renvoie plus d'exception si l'objet testé est null.
    if (modelAndView != null
      && !(modelAndView.getView() instanceof RedirectView)) {
      String requestUri = request.getRequestURI();
      boolean canCopy = false;

      for (String pattern : includePatterns) {
        if (StringUtils.contains(requestUri, pattern)) {
          canCopy = true;
          break;
        }
      }

      for (String pattern : excludePatterns) {
        if (StringUtils.contains(requestUri, pattern)) {
          canCopy = false;
          break;
        }
      }

      modelAndView.addObject("canCopyText", canCopy);
    }
  }
}
