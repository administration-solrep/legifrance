package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.commons.impl.model.dl.Legislature;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête pour lister les dossiers législatifs d'une législature")
public class DossiersLegislatifsListResponse extends Response {

  @Schema(description="Législature associée")
  private Legislature legislature;

  @Schema(description="Liste des dossiers législatifs répondant à la requête")
  private List<DossierLegislatifResult> dossiersLegislatifs = new ArrayList<>();

  public Legislature getLegislature() {
      return legislature;
  }

  public void setLegislature(Legislature legislature) {
      this.legislature = legislature;
  }

  public List<DossierLegislatifResult> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

}
