package fr.gouv.lf.engine.api.model.response.misc;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête pour lister les années sans table annuelle")
public class YearsWithNoTableResponse {

  @Schema(description="Liste des années", example="[2015,2016]")
  private List<Integer> lstYearDisabled = new ArrayList<>();

  public List<Integer> getLstYearDisabled() {
      return lstYearDisabled;
  }

}
