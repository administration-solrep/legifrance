/**
 *
 */
package fr.gouv.lf.commons.impl.model.article;

import java.util.Date;

import fr.gouv.lf.commons.core.enums.ModificationType;

public class ModifiedArticle extends FlatArticleVersion {

  private ModificationType modificationType;

  /**
   * DO NOT USE ! Jackson purpose only.
   */
  public ModifiedArticle() {
  }

  public ModifiedArticle(Article article, Date date, ModificationType modificationType) {
      super(article, date);
      this.path = "/" + article.getId();
      this.modificationType = modificationType;
  }

  public ModificationType getModificationType() {
      return modificationType;
  }

  public void setModificationType(ModificationType modificationType) {
      this.modificationType = modificationType;
  }

}
