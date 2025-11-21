package fr.gouv.lf.commons.es.intf;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Interface de configuration du mapping JSON pour la sérialisation et la désrialisation des
 * documents à indexer.
 *
 * @author gsimonet
 */
@FunctionalInterface
public interface IMapperConfigurator {

  /**
   * Configure l'instance de {@link ObjectMapper} utilisé pour la sérialisation des documents JSON
   * à indexer.
   *
   * @param mapper
   *           Mapper à configurer
   */
  void configureMapper(ObjectMapper mapper);
}
