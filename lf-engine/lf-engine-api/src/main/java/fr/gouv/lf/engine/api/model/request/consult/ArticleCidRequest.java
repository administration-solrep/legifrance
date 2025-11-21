package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête pour récupérer un article par son Chronical ID")
public class ArticleCidRequest {

  @Schema(description="Chronical ID de l'article", example="LEGIARTI000006307920",requiredMode = Schema.RequiredMode.REQUIRED)
  private String cid;

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

}
