package fr.gouv.lf.engine.api.model.request.chrono;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation d'un chronolegi
 */
@Schema(description = "requête de consultation de la liste des versions de l'article de manière chronologique.")
public class ChronoLegiArticleRequest {

  @Schema(example="LEGITEXT000006070721",description="Chronical ID du texte", requiredMode = Schema.RequiredMode.REQUIRED)
  private String textCid;

  @Schema(example="LEGIARTI000006070721",description="Chronical ID de l'article", requiredMode = Schema.RequiredMode.REQUIRED)
  private String elementCid;

  /**
   * Do not use ! Jackson purpose only.
   */
  public ChronoLegiArticleRequest() {
      super();
  }

  public ChronoLegiArticleRequest(String textCid, String elementCid) {
      this.textCid = textCid;
      this.elementCid = elementCid;
  }

  public String getTextCid() {
      return textCid;
  }

  public void setTextCid(String textCid) {
      this.textCid = textCid;
  }

  public String getElementCid() {
      return elementCid;
  }

  public void setElementCid(String elementCid) {
      this.elementCid = elementCid;
  }

}
