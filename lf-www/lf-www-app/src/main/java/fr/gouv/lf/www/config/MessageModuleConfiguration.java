package fr.gouv.lf.www.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

@Configuration
public class MessageModuleConfiguration {
  @Bean
  public ReloadableResourceBundleMessageSource messageSource() {
      ReloadableResourceBundleMessageSource source = new ReloadableResourceBundleMessageSource();
      source.setDefaultEncoding("UTF-8");
      source.setBasenames("classpath:messages/search", "classpath:messages/messages",
            "classpath:messages/consult", "classpath:messages/list", "classpath:messages/user"); // name of
      // the
      // resource
      // bundle
      source.setUseCodeAsDefaultMessage(true);
      return source;
  }

}
