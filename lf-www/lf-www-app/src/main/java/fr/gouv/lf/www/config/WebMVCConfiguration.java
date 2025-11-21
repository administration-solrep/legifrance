package fr.gouv.lf.www.config;

import fr.gouv.lf.www.filter.CanCopyTextInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.filter.LastModelAndViewInterceptor;
import fr.gouv.lf.www.filter.ThymeleafConstantsInterceptor;

/**
 * @author lreignat
 */
@Configuration
public class WebMVCConfiguration implements WebMvcConfigurer {

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  @Bean
  public LastModelAndViewInterceptor intercept() {
    return new LastModelAndViewInterceptor(this.externalUrl);
  }

  @Autowired
  private CanCopyTextInterceptor canCopyTextInterceptor;

  @Autowired
  private ThymeleafConstantsInterceptor thymeleafConstantsInterceptor;

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
      // @formatter:off
      registry.addInterceptor(intercept())
        .excludePathPatterns(GlobalConstants.INTERCEPTOR_EXCLUDE_PATTERNS)
        .excludePathPatterns(GlobalConstants.AJAX_PATH_PATERN);
      // @formatter:on
      registry.addInterceptor(canCopyTextInterceptor).addPathPatterns("/**");
      registry.addInterceptor(thymeleafConstantsInterceptor).addPathPatterns("/**");
  }
}
