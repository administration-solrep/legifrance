package fr.gouv.lf.www.filter;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.filter.UrlHandlerFilter;

@Configuration
public class LegifranceFilterRegistration {

  /**
   * Les URLs sont filtrées pour que les "/" en fin d'url soient ignorées.
   * Ainsi, l'envoi d'une requête « GET /home/ » peut être traité par une méthode de
   * contrôleur annotée avec @GetMapping("/home") ou @GetMapping("/home/").
   */
  @Bean
  public FilterRegistrationBean<OncePerRequestFilter> urlHandlerFilterRegistrationBean() {
    FilterRegistrationBean<OncePerRequestFilter> registrationBean = new FilterRegistrationBean<>();
    UrlHandlerFilter urlHandlerFilter = UrlHandlerFilter
      .trailingSlashHandler("/**")
      .wrapRequest()
      .build();
    registrationBean.setFilter(urlHandlerFilter);
    registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);

    // Ne pas exécuter ce filtre sur le ERROR dispatch
    registrationBean.setDispatcherTypes(DispatcherType.REQUEST, DispatcherType.FORWARD, DispatcherType.INCLUDE);
    return registrationBean;
  }

}
