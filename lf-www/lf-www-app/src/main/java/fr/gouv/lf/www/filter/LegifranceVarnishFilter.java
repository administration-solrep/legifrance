package fr.gouv.lf.www.filter;

import java.io.IOException;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

@Component
public class LegifranceVarnishFilter implements Filter {

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
      // nothing to do
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
        throws IOException, ServletException {
      HttpServletResponse httpResponse = (HttpServletResponse) response;
      httpResponse.addHeader("Surrogate-Control", "ESI/1.0");
      chain.doFilter(request, response);
  }

  @Override
  public void destroy() {
      // nothing to do
  }

}
