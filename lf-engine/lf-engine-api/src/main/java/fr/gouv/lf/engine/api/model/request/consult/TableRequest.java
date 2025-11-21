package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requête de récupération des tables annuelles")
public class TableRequest {

  @Schema(description="Année de début", example="2012")
  private int startYear;

  @Schema(description="Année de fin", example="2017",requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer endYear;

  public int getStartYear() {
      return startYear;
  }

  public void setStartYear(int startYear) {
      this.startYear = startYear;
  }

  public Integer getEndYear() {
      return endYear;
  }

  public void setEndYear(Integer endYear) {
      this.endYear = endYear;
  }

}
