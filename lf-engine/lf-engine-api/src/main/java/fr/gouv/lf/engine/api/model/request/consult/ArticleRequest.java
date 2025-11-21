package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête pour récupérer un article par son identifiant")
public class ArticleRequest {

  @Schema(description="Identifiant de l'article", example="LEGIARTI000006307920",requiredMode = Schema.RequiredMode.REQUIRED)
  private String id;


  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

}
