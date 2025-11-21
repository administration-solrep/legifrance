package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.commons.impl.model.da.DocumentAdministratif;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête pour lister les documents administratifs")
public class DocsAdminsListResponse extends Response {

  @Schema(description="Facette listant les années disponibles")
  private Facet years;

  @Schema(description="Liste des résultats de la page")
  private List<DocumentAdministratif> results = new ArrayList<>();

  @Schema(example="12",description="Nombre de résultats")
  private long totalResultNumber;

  // Accesseurs / Mutateurs

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

  public Facet getYears() {
      return years;
  }

  public void setYears(Facet years) {
      this.years = years;
  }

  public List<DocumentAdministratif> getResults() {
      return results;
  }

}
