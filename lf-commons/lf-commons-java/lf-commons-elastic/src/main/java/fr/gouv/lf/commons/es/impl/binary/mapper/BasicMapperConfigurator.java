package fr.gouv.lf.commons.es.impl.binary.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.gouv.lf.commons.es.intf.IMapperConfigurator;

/**
 * Configuration basique et par défaut d'un mappeur.
 *
 * @author gsimonet
 */
public class BasicMapperConfigurator implements IMapperConfigurator {

  @Override
  public void configureMapper(ObjectMapper mapper) {
      // Rien de particulier.
  }

}
