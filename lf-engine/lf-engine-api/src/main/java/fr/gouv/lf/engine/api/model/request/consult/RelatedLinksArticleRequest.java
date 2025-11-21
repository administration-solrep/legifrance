package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation d'un chronolegi
 */
@Schema(description = "requête de récupération des liens de citation d'un article")
public class RelatedLinksArticleRequest {

  @Schema(example="LEGIARTI000032207188",description="Identifiant de l'article", requiredMode = Schema.RequiredMode.REQUIRED)
  private String articleId;

  /**
   * Do not use ! Jackson purpose only.
   */
  public RelatedLinksArticleRequest() {
      super();
  }

  public RelatedLinksArticleRequest(String articleId) {
      this.articleId = articleId;
  }

  public String getArticleId() {
      return articleId;
  }

  public void setArticleId(String articleId) {
      this.articleId = articleId;
  }

}
