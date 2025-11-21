package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête de consultation d'un dossier législatif")
public class DossierLegislatifRequest {

  @Schema(description="Identifiant du dossier législatif", example="JORFDOLE000038049286",requiredMode = Schema.RequiredMode.REQUIRED)
  private String id;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

}
