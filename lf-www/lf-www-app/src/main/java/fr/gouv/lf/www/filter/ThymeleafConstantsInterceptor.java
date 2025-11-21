package fr.gouv.lf.www.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import fr.gouv.lf.www.utils.ThymeleafConstantsInjector;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ThymeleafConstantsInterceptor implements HandlerInterceptor {

  @Autowired
  protected ThymeleafConstantsInjector thymeleafConstantsInjector;


  @Override
  public void postHandle(
      HttpServletRequest request,
      HttpServletResponse response,
      Object handler,
      ModelAndView modelAndView
      ) throws Exception {

    // Enrichissement du model avec les constantes pour Thymeleaf
    if (modelAndView != null && !(modelAndView.getView() instanceof RedirectView)) {
      thymeleafConstantsInjector.enrich(modelAndView);
    }
  }
}
