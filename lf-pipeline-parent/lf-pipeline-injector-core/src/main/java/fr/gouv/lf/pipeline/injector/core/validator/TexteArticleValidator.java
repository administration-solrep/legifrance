package fr.gouv.lf.pipeline.injector.core.validator;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.conteneur.TexteArticle;

public class TexteArticleValidator implements EsValidator<TexteArticle> {
  /**
   * Constructeur privé
   */
  private TexteArticleValidator() {
      // NOP
  }

  private static class TexteArticleValidatorHolder {
      private TexteArticleValidatorHolder() {
        // NOP
      }

      private static final TexteArticleValidator instance = new TexteArticleValidator();
  }

  public static TexteArticleValidator getInstance() {
      return TexteArticleValidatorHolder.instance;
  }

  @Override
  public void validate(TexteArticle es) {
      if (StringUtils.isBlank(es.getId())) {
        throw new TechnicalException("L'identifiant du texte/article est vide.");
      }
  }
}
