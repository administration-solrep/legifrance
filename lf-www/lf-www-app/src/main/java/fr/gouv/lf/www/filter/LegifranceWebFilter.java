package fr.gouv.lf.www.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.catalina.util.URLEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.system.helper.SessionHelper;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LegifranceWebFilter implements Filter {
  private static final Logger LOGGER = LoggerFactory.getLogger(LegifranceWebFilter.class);
  private static final String DEBUG_INIT_MESSAGE = "Initialisation du filtre pour la servlet de Legifrance";

  private URLEncoder encoder;

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
    if (LOGGER.isDebugEnabled()) {
      LOGGER.debug(DEBUG_INIT_MESSAGE);
    }

    encoder = new URLEncoder();
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
    throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;

    // Par défaut la requête n'est pas en erreur
    httpRequest.setAttribute("isError", false);

    // Add ajax Attribute
    if (isAjaxRequest(httpRequest)) {
      httpRequest.setAttribute(GlobalConstants.AJAX_REQUEST_ATTRIBUTE_NAME, true);
    }

    String errorMsg = SessionHelper.getErrorMessage(httpRequest);
    if (errorMsg != null) {
      httpRequest.setAttribute(SessionHelper.getErrorAttributeName(), errorMsg);
    }

    httpRequest.setAttribute("URLEncoder", encoder);
    httpRequest.setCharacterEncoding(StandardCharsets.UTF_8.name());

    response.setCharacterEncoding(StandardCharsets.UTF_8.name());

    MDC.put("session", httpRequest.getSession(true).getId());

    chain.doFilter(httpRequest, response);

  }

  @Override
  public void destroy() {
    // rien à faire

  }

  private boolean isAjaxRequest(HttpServletRequest request) {

    String[] ajaxPatterns = GlobalConstants.AJAX_PATH_PATERN;
    String currentRequest = request.getRequestURI();

    PathMatcher matcher = new AntPathMatcher();

    for (String pattern : ajaxPatterns) {
      if (matcher.match(pattern, currentRequest)) {
        return true;
      }
    }
    return false;
  }

}
