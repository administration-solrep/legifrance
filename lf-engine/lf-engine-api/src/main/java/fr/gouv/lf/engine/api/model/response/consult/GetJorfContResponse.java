package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Réponse à une requête de N derniers JO")
public class GetJorfContResponse extends Response {

  @Schema(description="Liste des N derniers conteneurs")
  private List<FullConteneur> containers = new ArrayList<>();

  @Schema(description="Nombre de résultats", example="5")
  private long totalNbResult;

  public List<FullConteneur> getContainers() {
      return containers;
  }

  public long getTotalNbResult() {
      return totalNbResult;
  }

  public void setTotalNbResult(long totalHits) {
      this.totalNbResult = totalHits;
  }

}
