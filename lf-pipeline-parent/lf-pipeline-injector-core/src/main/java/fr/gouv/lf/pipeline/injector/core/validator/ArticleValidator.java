package fr.gouv.lf.pipeline.injector.core.validator;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.article.Article;

public class ArticleValidator implements EsValidator<Article> {

  /**
   * Constructeur privé
   */
  private ArticleValidator() {
      // NOP
  }

  private static class ArticleValidatorHolder {
      private ArticleValidatorHolder() {
        // NOP
      }

      private static final ArticleValidator instance = new ArticleValidator();
  }

  public static ArticleValidator getInstance() {
      return ArticleValidatorHolder.instance;
  }

  @Override
  public void validate(Article es) {
      if (StringUtils.isBlank(es.getId())) {
        throw new TechnicalException("L'identifiant de l'article est vide.");
      }
  }

}
