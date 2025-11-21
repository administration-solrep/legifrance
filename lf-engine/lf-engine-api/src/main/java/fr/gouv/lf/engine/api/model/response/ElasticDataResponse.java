package fr.gouv.lf.engine.api.model.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Résultat d'une requête pour récupérer les informations sur les index ElasticSearch")
public class ElasticDataResponse {

  @Schema(description="Liste des informations par index")
  private List<ElasticData> lstData = null;

  public List<ElasticData> getLstData() {
      return lstData;
  }

  public void setLstData(List<ElasticData> lstData) {
      this.lstData = lstData;
  }

}
