package fr.gouv.lf.pipeline.injector.core.validator;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;

public class FlatTexteVersionValidator implements EsValidator<FlatTexteVersion> {

  /**
   * Constructeur privé
   */
  private FlatTexteVersionValidator() {
      // NOP
  }

  private static class FlatTexteVersionValidatorHolder {
      private FlatTexteVersionValidatorHolder() {
        // NOP
      }

      private static final FlatTexteVersionValidator instance = new FlatTexteVersionValidator();
  }

  public static FlatTexteVersionValidator getInstance() {
      return FlatTexteVersionValidatorHolder.instance;
  }

  @Override
  public void validate(FlatTexteVersion es) {
      if (StringUtils.isBlank(es.getId())) {
        throw new TechnicalException("L'identifiant du texte est vide.");
      }
  }

}
