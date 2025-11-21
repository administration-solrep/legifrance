package fr.gouv.lf.commons.impl.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import fr.gouv.lf.commons.es.intf.IMapperConfigurator;

public class MapperConfigurator implements IMapperConfigurator {

  @Override
  public void configureMapper(ObjectMapper mapper) {
      mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
  }

}
