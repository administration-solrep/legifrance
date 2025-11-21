package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête paginée pour lister les textes Lois, Décrets, Arrêtés")
public class LODAListResponse extends Response {

  @Schema(description="Liste des résultats de la page")
  private List<LODAListResult> results = new ArrayList<>();

  @Schema(description="Facette listant les différentes natures de texte")
  private Facet natures;

  @Schema(description="Facette listant les différents états juridiques")
  private Facet legalStatus;

  @Schema(example="12",description="Nombre de résultats")
  private long totalResultNumber;

  // Accesseurs / Mutateurs

  public List<LODAListResult> getResults() {
      return results;
  }

  public void setResults(List<LODAListResult> results) {
      this.results = results;
  }

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

  public Facet getLegalStatus() {
      return legalStatus;
  }

  public void setLegalStatus(Facet legalStatus) {
      this.legalStatus = legalStatus;
  }

  public Facet getNatures() {
      return natures;
  }

  public void setNatures(Facet natures) {
      this.natures = natures;
  }

}
