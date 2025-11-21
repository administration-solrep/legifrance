package fr.gouv.lf.engine.api.model.request.chrono;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * Requête de consultation d'un chronolegi
 */
@Schema(description = "requête de consultation des anciens textes d'un article")
public class AnciensTextsArticleRequest {

  @Schema(example="LEGITEXT000006070721",description="Chronical ID du texte")
  private String textCid;

  @Schema(example="LEGIARTI000006070721",description="Chronical ID de l'article")
  private String articleCid;

  @Schema(example="1538352000000",description="Date de référence")
  private Date date;

  /**
   * Do not use ! Jackson purpose only.
   */
  public AnciensTextsArticleRequest() {
      super();
  }

  public AnciensTextsArticleRequest(String textCid, String articleCid, Date date) {
      this.textCid = textCid;
      this.articleCid = articleCid;
      this.date = date;
  }

  public String getTextCid() {
      return textCid;
  }

  public void setTextCid(String textCid) {
      this.textCid = textCid;
  }

  public String getArticleCid() {
      return articleCid;
  }

  public void setArticleCid(String articleCid) {
      this.articleCid = articleCid;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }


}
