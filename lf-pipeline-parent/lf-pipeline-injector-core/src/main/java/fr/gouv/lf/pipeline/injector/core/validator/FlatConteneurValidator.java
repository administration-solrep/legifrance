package fr.gouv.lf.pipeline.injector.core.validator;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.conteneur.FlatConteneur;

public class FlatConteneurValidator implements EsValidator<FlatConteneur> {

  /**
   * Constructeur privé
   */
  private FlatConteneurValidator() {
      // NOP
  }

  private static class FlatConteneurValidatorHolder {
      private FlatConteneurValidatorHolder() {
        // NOP
      }

      private static final FlatConteneurValidator instance = new FlatConteneurValidator();
  }

  public static FlatConteneurValidator getInstance() {
      return FlatConteneurValidatorHolder.instance;
  }

  @Override
  public void validate(FlatConteneur es) {
      if (StringUtils.isBlank(es.getId())) {
        throw new TechnicalException("L'identifiant du conteneur est vide.");
      }
  }

}
