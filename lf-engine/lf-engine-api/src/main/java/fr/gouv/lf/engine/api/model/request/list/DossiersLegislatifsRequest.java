package fr.gouv.lf.engine.api.model.request.list;

import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête pour lister les dossiers législatifs d'une législature")
public class DossiersLegislatifsRequest {

  @Schema(example="15",description="Identifiant de la législature", requiredMode = Schema.RequiredMode.REQUIRED)
  private int legislatureId;

  @Schema(example="LOI_PUBLIEE",description="Type de dossier législatif", requiredMode = Schema.RequiredMode.REQUIRED)
  private DossierLegislatifType type;

  public int getLegislatureId() {
      return legislatureId;
  }

  public void setLegislatureId(int legislatureId) {
      this.legislatureId = legislatureId;
  }

  public DossierLegislatifType getType() {
      return type;
  }

  public void setType(DossierLegislatifType type) {
      this.type = type;
  }

}
