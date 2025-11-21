package fr.gouv.lf.www.filter;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.ResourceBundle;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.consult.url.eli.service.EliService;
import fr.gouv.lf.www.consult.url.jopdf.service.JoPdfRedirectService;
import fr.gouv.lf.www.consult.url.waspad.service.WaspadRedirectService;
import fr.gouv.lf.www.debug.dto.LegiRequest;
import fr.gouv.lf.www.system.helper.SessionHelper;

public class LastModelAndViewInterceptor implements HandlerInterceptor {

  private static final Logger LOGGER = LoggerFactory.getLogger(LastModelAndViewInterceptor.class);

  private HashMap<String, String> usualRedirectionMap = new HashMap<>();

  private String externalUrl;

  @Autowired
  private EliService eliService;

  @Autowired
  private WaspadRedirectService waspadService;

  @Autowired
  private JoPdfRedirectService joPdfService;

  @Autowired
  private XssSanitizer xssSanitizer;

  public LastModelAndViewInterceptor(String externalUrl) {
    super();
    this.externalUrl = externalUrl;
  }

  @PostConstruct
  public void init() {
    ResourceBundle bundle = ResourceBundle.getBundle("redirection");
    Enumeration<String> keys = bundle.getKeys();
    while (keys.hasMoreElements()) {
      String key = keys.nextElement();
      usualRedirectionMap.put(key, bundle.getString(key));
      LOGGER.debug("redirection de {} vers {}", key, bundle.getString(key));
    }
  }

  /**
   * Execute process before handle request
   */
  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
      Object handler) throws Exception {

    SessionHelper.removeAttributes(request, SessionHelper.getErrorAttributeName());

    if (RequestMethod.GET.equals(RequestMethod.valueOf(request.getMethod()))) {
      doGetPreHandle(request);
    }

    String requestURI = sanitize(request.getRequestURI());

    if (isUsualRedirectService(requestURI)) {
      return this.usualRedirect(request, response, requestURI);
    }

    if (requestURI.contains("jo_pdf")) {
      return this.joPdfService.redirect(request, response);
    }

    if (requestURI.contains("WAspad")) {

      return this.waspadService.redirect(request, response);
    }

    // Pour les URLs de type Eli ou Alias, redirection vers l'article ou le JO
    // cible.
    if (isUrlEliForJoOrArticle(requestURI)) {
      return this.eliService.redirect(request, response);
    }

    return HandlerInterceptor.super.preHandle(request, response, handler);
  }

  /**
   * Execute process after handle request (but before commit request)
   */
  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
      ModelAndView modelAndView) throws Exception {

    if (RequestMethod.GET.equals(RequestMethod.valueOf(request.getMethod()))) {
      doGetPostHandle(request, modelAndView);
    }

    if (modelAndView != null && "displayAucunContenu".equals(modelAndView.getViewName())) {
      // Écriture dans un fichier de log dedie.
      LOGGER.error("Pas de contenu disponible pour l'URL {}", request.getRequestURL());
    }

    if (RequestMethod.POST.equals(RequestMethod.valueOf(request.getMethod()))) {
      doPostPostHandle(request);
    }
    HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
  }

  /**
   * Execute process when request has been committed and the view has been shown
   */
  @Override
  public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
      Object handler, Exception ex) throws Exception {

    if (RequestMethod.GET.equals(RequestMethod.valueOf(request.getMethod()))) {
      SessionHelper.clearLegiRequestModel(request, externalUrl);
    }
    HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
  }

  private void doGetPreHandle(HttpServletRequest request) {
    LegiRequest currentRequest = new LegiRequest(request.getMethod(), null,
        getRequestString(request));

    currentRequest.setPreviousRequest(SessionHelper.getLegiRequest(request, externalUrl));

    SessionHelper.addLegiRequest(request, currentRequest, externalUrl);
  }

  private void doGetPostHandle(HttpServletRequest request, ModelAndView currentModel) {
    LegiRequest currentRequest = SessionHelper.getLegiRequest(request, externalUrl);
    currentRequest.setModel(currentModel);

    SessionHelper.addLegiRequest(request, currentRequest, externalUrl);
  }

  private void doPostPostHandle(HttpServletRequest request) {
    LegiRequest previousRequest = SessionHelper.getLegiRequest(request, externalUrl);

    if (previousRequest == null) {
      previousRequest = new LegiRequest(request.getMethod(),
          new ModelAndView(SessionHelper.getDefaultViewAttributeName()),
          getRequestString(request));

    }

    LOGGER.debug("Add Model into session => method : {}, url : {}, sessionModel : {}",
        request.getMethod(), request.getRequestURL(),
        previousRequest.getModel() == null ? "noModel" : previousRequest.getModel().getModel());
  }

  private String getRequestString(HttpServletRequest request) {
    StringBuffer url = new StringBuffer(externalUrl + request.getServletPath());
    if (!url.toString().endsWith("/") && !url.toString().contains("/contenu/")) {
      url.append("/");
    }
    /*
     * Vérification que contextPath de la request correspond au contextPath de la
     * servlet Vérifier
     * que le query string est bien au bon format (key=value) Sanitizer chaque pair
     * key,value de
     * la queryString Sanitizer anti XSS l'URL + le queryString
     */

    String currentRequestURL = constructSafeUrl(url, request.getQueryString());
    if (isValidURL(currentRequestURL)) {
      return currentRequestURL;
    }

    return GlobalConstants.URL_DELIMITER;
  }

  private String constructSafeUrl(StringBuffer url, String params) {
    StringBuilder builder = new StringBuilder();
    String safeUrl = xssSanitizer.stripXSS(url.toString());
    builder.append(safeUrl);
    if (params != null) {
      String safeParams = constructSafeParams(params);
      if (StringUtils.isNoneEmpty(safeParams)) {
        builder.append("?");
        builder.append(safeParams);
      }
    }
    return builder.toString();
  }

  private String constructSafeParams(String params) {
    StringBuilder builder = new StringBuilder();
    String[] paramArray = params.split("&");
    for (String param : paramArray) {
      String sanitizeParam = xssSanitizer.stripXSS(param);
      if (sanitizeParam.equals(param)) {
        builder.append(sanitizeParam);
        builder.append("&");
      }
    }

    if (!builder.toString().isEmpty()) {
      // Si notre string n'est pas vide on supprime le dernier &
      return builder.substring(0, builder.toString().length() - 1);
    } else {
      // Sinon c'est qu'il nexiste pas de paramètres donc on renvoie vide
      return "";
    }

  }

  private static boolean isValidURL(String requestUrl) {
    URL url = null;
    try {
      url = new URL(requestUrl);
      url.toURI();
    } catch (MalformedURLException | URISyntaxException e) {
      LOGGER.warn("URL {} not valid", requestUrl);
      return false;
    }
    return true;

  }

  /**
   * Methode permettant de filtrer les URLs Eli sujettes a redirection.
   * Sont concernees les URLs :
   * <li>Pour les textes des JOs</li>
   * <li>Pour les articles des JOs</li>
   *
   * @param requestURI URI de l'URL.
   * @return {@code true} si URL sujette a redirection, {@code false} sinon.
   */
  private static boolean isUrlEliForJoOrArticle(String requestURI) {
    return StringUtils.isNotEmpty(requestURI) && requestURI.contains("eli")
        && (requestURI.contains("article") || requestURI.contains("texte"));
  }

  private boolean isUsualRedirectService(String requestURI) {

    return usualRedirectionMap.containsKey(requestURI);
  }

  private boolean usualRedirect(HttpServletRequest request, HttpServletResponse response, String requestURI)
      throws IOException {

    if ("HTTP410".equals(usualRedirectionMap.get(requestURI))) {
      response.sendError(HttpServletResponse.SC_GONE);
      return false;
    }
    String urlRedirect = buildUrl(sanitize(request.getRequestURL().toString()), usualRedirectionMap.get(requestURI));

    if (StringUtils.isNotBlank(urlRedirect)) {
      LOGGER.debug("Redirection vers la page {}.", urlRedirect);
      response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
      response.setHeader("Location", urlRedirect);
    }
    return false;
  }

  protected String buildUrl(String requestUrl, String value) throws MalformedURLException {
    URL url = new URL(requestUrl);
    if (StringUtils.isNotEmpty("http") && StringUtils.isNotEmpty(url.getAuthority())
        && StringUtils.isNotEmpty(value)) {
      StringBuilder sb = new StringBuilder();
      sb
        .append(externalUrl)
        .append(value);
      return sb.toString();
    }
    return url.toString();
  }

  private String sanitize(String URL) {
    if (URL == null) {
      return null;
    }
    return URL.replaceAll("\\r\\n|\\r|\\n", "");
  }
}
