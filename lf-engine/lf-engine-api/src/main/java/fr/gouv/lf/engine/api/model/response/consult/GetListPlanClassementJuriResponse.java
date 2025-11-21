package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "réponse de consultation des plans de classement Juri")
public class GetListPlanClassementJuriResponse extends Response {

  @Schema(description="Liste des plan de classement")
  private List<Nomenclature> listPlanClassement = new ArrayList<>();

  @Schema(example="12",description="Nombre de résultats")
  private long totalNbResult;

  public List<Nomenclature> getListPlanClassementJuri() {
      return listPlanClassement;
  }

  public void setListPlanClassementJuri(List<Nomenclature> listPlanClassement) {
      this.listPlanClassement = listPlanClassement;
  }

  public long getTotalNbResult() {
      return totalNbResult;
  }

  public void setTotalNbResult(long totalNbResult) {
      this.totalNbResult = totalNbResult;
  }
}
