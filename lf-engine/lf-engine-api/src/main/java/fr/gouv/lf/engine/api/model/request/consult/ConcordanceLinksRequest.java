package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "requête de récupération des liens de concordance d'un article")
public class ConcordanceLinksRequest {

  @Schema(example="LEGIARTI000006419320",description="Identifiant de l'article", requiredMode = Schema.RequiredMode.REQUIRED)
  private String articleId;

  /**
   * Do not use ! Jackson purpose only.
   */
  public ConcordanceLinksRequest() {
      super();
  }

  public ConcordanceLinksRequest(String articleId) {
      this.articleId = articleId;
  }

  public String getArticleId() {
      return articleId;
  }

  public void setArticleId(String articleId) {
      this.articleId = articleId;
  }

}
