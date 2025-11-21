package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Réponse à une requête de consultation d'un dossier législatif")
public class ConsultDossierLegislatifResponse extends ConsultResponse {

  @Schema(description="Dossier législatif")
  private DossierLegislatif dossierLegislatif;

  public DossierLegislatif getDossierLegislatif() {
      return dossierLegislatif;
  }

  public void setDossierLegislatif(DossierLegislatif dossierLegislatif) {
      this.dossierLegislatif = dossierLegislatif;
  }

}
