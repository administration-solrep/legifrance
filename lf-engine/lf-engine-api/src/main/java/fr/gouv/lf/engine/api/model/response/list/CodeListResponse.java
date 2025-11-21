package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête paginée pour lister les codes")
public class CodeListResponse extends Response {

  @Schema(description="Liste des résultats de la page")
  private List<CodeListResult> results = new ArrayList<>();

  @Schema(description="Facette listant les différents états juridiques")
  private Facet states;

  @Schema(description="Facette listant les titres des codes disponibles")
  private Facet codeNames;

  @Schema(example="12",description="Nombre de résultats")
  private long totalResultNumber;

  // Accesseurs / Mutateurs

  public List<CodeListResult> getResults() {
      return results;
  }

  public void setResults(List<CodeListResult> results) {
      this.results = results;
  }

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

  public Facet getStates() {
      return states;
  }

  public void setStates(Facet states) {
      this.states = states;
  }

  public Facet getCodeNames() {
      return codeNames;
  }

  public void setCodeNames(Facet codeNames) {
      this.codeNames = codeNames;
  }

}
