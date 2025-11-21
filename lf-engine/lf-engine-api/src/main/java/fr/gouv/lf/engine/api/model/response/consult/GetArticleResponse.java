package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.article.Article;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "réponse de consultation d'un article")
public class GetArticleResponse extends ConsultResponse {

  @Schema(description="Détail de l'article")
  private Article article;

  public Article getArticle() {
      return article;
  }

  public void setArticle(Article article) {
      this.article = article;
  }

}
