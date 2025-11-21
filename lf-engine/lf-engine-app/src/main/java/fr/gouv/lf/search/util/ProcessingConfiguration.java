package fr.gouv.lf.search.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.TimeZone;

@Configuration
public class ProcessingConfiguration {

  @Bean
  @Scope("singleton")
  public ObjectMapper objectMapper() {
    return getBasicObjectMapper();
  }

  public static ObjectMapper getBasicObjectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    mapper.configure(MapperFeature.DEFAULT_VIEW_INCLUSION, true);
    mapper.setTimeZone(TimeZone.getTimeZone("Europe/Paris"));
    return mapper;
  }

}
