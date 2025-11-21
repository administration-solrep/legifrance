package fr.gouv.lf.www.filter;

import java.io.IOException;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LegifranceInfoFilter implements Filter {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegifranceInfoFilter.class);
  private static final String DEBUG_INIT_MESSAGE = "Initialisation du filtre pour l'affichage des infos";

  @Value("${captcha.key}")
  private String captchaKey;


  @Value("${display.onboarding:false}")
  private boolean onboarding=false;

  @Value("${display.popin.satisfaction:false}")
  private boolean popinSatisfaction=false;

  @Value("${display.popin.satisfaction.timer:3}")
  private int popinSatisfactionTimer=3;

  /**
   * {@code Filter} initialization
   *
   * @see jakarta.servlet.Filter#init(jakarta.servlet.FilterConfig)
   */
  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
      LOGGER.debug(DEBUG_INIT_MESSAGE);

  }

  /**
   * {@code Filter} process. Add menu list into request attributes
   *
   * @see jakarta.servlet.Filter#doFilter(jakarta.servlet.ServletRequest,
   *      jakarta.servlet.ServletResponse, jakarta.servlet.FilterChain)
   */
  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
        throws IOException, ServletException {

      HttpServletRequest httpRequest = (HttpServletRequest) request;

      httpRequest.setAttribute("captchaKey", captchaKey);
      httpRequest.setAttribute("displayOnboarding", onboarding);
      httpRequest.setAttribute("displayPopinSatisfaction", popinSatisfaction);
      httpRequest.setAttribute("displayPopinSatisfactionTimer",popinSatisfactionTimer);

      chain.doFilter(httpRequest, response);

  }

  /**
   * Destroy {@code Filter} method
   *
   * Do nothing
   *
   * @see jakarta.servlet.Filter#destroy()
   */
  @Override
  public void destroy() {
      // Nothing to do

  }

}
