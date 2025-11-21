package fr.gouv.lf.www.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.dialect.AbstractProcessorDialect;

import fr.gouv.lf.www.processor.SpacesDialect;

@Configuration
public class SpacesConfiguration {
  @Bean
  public AbstractProcessorDialect whiteSpaceNormalizedDialect() {
      return new SpacesDialect();
  }

}
