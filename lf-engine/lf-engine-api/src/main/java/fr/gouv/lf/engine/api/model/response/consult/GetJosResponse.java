package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Réponse à une requête de recherche de JO")
public class GetJosResponse extends Response {

  @Schema(description="Liste des éléments trouvés")
  private List<GetJorfContResponseItem> items = new ArrayList<>();

  @Schema(example="12",description="Nombre de résultats")
  private long totalNbResult;

  public List<GetJorfContResponseItem> getItems() {
      return items;
  }

  public void setItems(List<GetJorfContResponseItem> items) {
      this.items = items;
  }

  public long getTotalNbResult() {
      return totalNbResult;
  }

  public void setTotalNbResult(long totalHits) {
      this.totalNbResult = totalHits;
  }

}
