package fr.gouv.lf.pipeline.injector.core.validator;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;

public class TexteSimpleValidator implements EsValidator<TexteSimple> {
  /**
   * Constructeur privé
   */
  private TexteSimpleValidator() {
      // NOP
  }

  private static class ArticleValidatorHolder {
      private ArticleValidatorHolder() {
        // NOP
      }

      private static final TexteSimpleValidator instance = new TexteSimpleValidator();
  }

  public static TexteSimpleValidator getInstance() {
      return ArticleValidatorHolder.instance;
  }

  @Override
  public void validate(TexteSimple es) {
      if (StringUtils.isBlank(es.getId())) {
        throw new TechnicalException("L'identifiant du texte est vide.");
      }
  }
}
