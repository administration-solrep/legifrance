package fr.gouv.lf.pipeline.injector.core.validator;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;

public class FlatTexteValidator implements EsValidator<FlatTexte> {
  /**
   * Constructeur privé
   */
  private FlatTexteValidator() {
      // NOP
  }

  private static class FlatTexteValidatorHolder {
      private FlatTexteValidatorHolder() {
        // NOP
      }

      private static final FlatTexteValidator instance = new FlatTexteValidator();
  }

  public static FlatTexteValidator getInstance() {
      return FlatTexteValidatorHolder.instance;
  }

  @Override
  public void validate(FlatTexte es) {
      if (StringUtils.isBlank(es.getId())) {
        throw new TechnicalException("L'identifiant du texte est vide.");
      }
  }

}
