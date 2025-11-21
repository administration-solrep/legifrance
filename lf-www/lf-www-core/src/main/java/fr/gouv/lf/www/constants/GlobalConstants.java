package fr.gouv.lf.www.constants;

/**
 * Define global w constants
 *
 * @author lreignat
 *
 */
public final class GlobalConstants {

  private GlobalConstants() {
      super();
  }

  public static final String REDIRECT = "redirect:";
  public static final String AJAX_REQUEST_ATTRIBUTE_NAME = "ajaxRequest";
  public static final String URL_DELIMITER = "/";
  public static final String ACCOUNT_VIEW_PAGE = "Se connecter";
  public static final String USER_SESSION_ATTRIBUTE = "user";

  public static final String EMPTY_VIEW = "";

  public static final String ERROR_VIEW = "error";
  public static final String ERROR_PAGE_NOT_FOUND_VIEW = "error/404.html";
  public static final String ERROR_UNAUTHORIZED_VIEW = "error/401.html";
  public static final String ERROR_CLIENT_VIEW = "error/4xx.html";
  public static final String ERROR_SERVER_VIEW = "error/5xx.html";
  public static final String ERROR_URL = URL_DELIMITER + ERROR_VIEW;

  public static final String[] AJAX_PATH_PATERN = new String[] { "/searchbase/**", "/suggest/**",
        "/**/ajax", "/search/advancedFacet/**", "/search/createRule**", "/csrf-token"};
  public static final String[] INTERCEPTOR_EXCLUDE_PATTERNS = new String[] { "/resources/**",
        "/webjars/**", "/error",  "/contenu/logo*","/contenu/pied-de-page*", "/contenuREST/**",
        "/contenu/en-tete*",  "/contenu/menu*", "/contenu/**/*.html"};
}
