package fr.gouv.lf.engine.api.model.request.list;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Requête pour lister les documents administratifs")
public class DocsAdminsListRequest {

  @Schema(example="[2016,2017]",description="Liste des années à filtrer")
  private List<String> years = new ArrayList<>();

  public DocsAdminsListRequest() {
      super();
  }

  public List<String> getYears() {
      return years;
  }

}
