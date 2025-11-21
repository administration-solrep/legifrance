package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation pour un article avec son id et num.
 *
 * @author Sopra-Steria.
 */
@Schema(description = "requête de consultation d'un article du fonds data_article avec son ID et son numéro")
public class ArticleConsultWithIdAndNum {
  @Schema(example = "LEGITEXT000006075116", description = "ID du LEGITEXT cible")
  private String id;
  @Schema(example = "5-8", description = "Numéro de l'article cible")
  private String num;

  public ArticleConsultWithIdAndNum() {
    super();
  }

  public ArticleConsultWithIdAndNum(String id, String num) {
    super();
    this.id = id;
    this.num = num;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getNum() {
    return num;
  }

  public void setNum(String num) {
    this.num = num;
  }

}
