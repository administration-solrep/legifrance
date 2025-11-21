package fr.gouv.lf.search.exception;

import fr.gouv.lf.commons.core.exceptions.AbstractLegiException;

public class EngineSearchException extends AbstractLegiException {

  private static final long serialVersionUID = 4034279171600165249L;

  private static final String INVALID_BUILDER =
        "La construction avec %s est impossible, car %s est manquant";

  private static final String INVALID_REQUEST =
        "La requête \"%s\" n'est pas pertinente pour le fond %s";

  private static final String INVALID_CONFIGURATION_ANNOTATION =
        "La class %s n'est pas une configuration de fond";

  private static final String INVALID_FOND_CONFIGURATION =
        "Impossible d'instancier %s avec un constructeur vide";

  private static final String FACET_NOT_EXISTS = "La facette %s n'existe pas dans le fond %s";

  private static final String INVALID_RESPONSE_TYPE = "Le champ %s n'est pas du type attendu";

  private EngineSearchException(String message) {
      super(message);
  }

  private EngineSearchException(String message, Throwable cause) {
      super(message, cause);
  }

  public static EngineSearchException createExceptionForInvalidBuilder(
        String className, String property) {
      return new EngineSearchException(String.format(INVALID_BUILDER, className, property));
  }

  public static EngineSearchException createExceptionForInvalidRequest(
        String requestName, String fond) {
      return new EngineSearchException(String.format(INVALID_REQUEST, requestName, fond));
  }

  public static EngineSearchException createExceptionForInvalidConfigurationAnnotation(
        String className) {
      return new EngineSearchException(String.format(INVALID_CONFIGURATION_ANNOTATION, className));
  }

  public static EngineSearchException createExceptionForInvalidFondConfiguration(
        String beanClassName, Throwable e) {
      return new EngineSearchException(String.format(INVALID_FOND_CONFIGURATION, beanClassName), e);
  }

  public static EngineSearchException createExceptionForFacetNotExists(String facet, String fond) {
      return new EngineSearchException(String.format(FACET_NOT_EXISTS, facet, fond));
  }

  public static EngineSearchException createExceptionInvalidResponseType(String field,
        Throwable e) {
      return new EngineSearchException(String.format(INVALID_RESPONSE_TYPE, field), e);
  }

}
