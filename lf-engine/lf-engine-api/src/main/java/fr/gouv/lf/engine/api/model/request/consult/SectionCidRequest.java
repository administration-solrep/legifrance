package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête pour récupérer une section par son Chronical CID")
public class SectionCidRequest {

  @Schema(description="Chronical CID de la section", example="LEGISCTA000006163288",requiredMode = Schema.RequiredMode.REQUIRED)
  private String cid;

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

}
