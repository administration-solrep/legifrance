package fr.gouv.lf.www.filter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LegifranceBreadCrumbFilter implements Filter {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegifranceBreadCrumbFilter.class);
  private static final String DEBUG_INIT_MESSAGE = "Initialisation du filtre pour le fil d'ariane";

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

      List<Breadcrumb> lstCrumbs = new ArrayList<>();
      String breadCrumbText = "";

      if (Menu.getSelectedElement() != null) {
        lstCrumbs = Menu.manageBreadCrumb(Menu.getSelectedElement().toString());
        breadCrumbText = lstCrumbs.stream().map(Breadcrumb::getText)
              .collect(Collectors.joining(" - "));
      }

      httpRequest.setAttribute("breadcrumbList", lstCrumbs);
      httpRequest.setAttribute("breadcrumbText", breadCrumbText);
      httpRequest.setAttribute("breadcrumbLast", breadCrumbText);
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
