package fr.gouv.lf.engine.api.model.request.consult;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * Requête de consultation d'un chronolegi
 */
@Schema(description = "Requête de récupération des articles, ayant un Chronical ID différent et portant le même numéro dans toutes les versions du texte")
public class SameNumArticleRequest {

  @Schema(example="LEGITEXT000006070721",description="Chronical ID du texte", requiredMode = Schema.RequiredMode.REQUIRED)
  private String textCid;

  @Schema(example="LEGIARTI000006419319",description="Chronical ID de l'article", requiredMode = Schema.RequiredMode.REQUIRED)
  private String articleCid;

  @Schema(example="16",description="Numéro de l'article", requiredMode = Schema.RequiredMode.REQUIRED)
  private String articleNum;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.DEFAULT_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15",description="Date de référence", requiredMode = Schema.RequiredMode.REQUIRED)
  private Date date;

  /**
   * Do not use ! Jackson purpose only.
   */
  public SameNumArticleRequest() {
      super();
  }

  public SameNumArticleRequest(String textCid, String articleCid, String articleNum, Date date) {
      this.textCid = textCid;
      this.articleCid = articleCid;
      this.articleNum = articleNum;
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

  public String getArticleNum() {
      return articleNum;
  }

  public void setArticleNum(String articleNum) {
      this.articleNum = articleNum;
  }


}
