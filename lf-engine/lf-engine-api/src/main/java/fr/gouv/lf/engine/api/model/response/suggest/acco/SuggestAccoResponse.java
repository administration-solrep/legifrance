package fr.gouv.lf.engine.api.model.response.suggest.acco;

import fr.gouv.lf.engine.api.model.response.suggest.AbstractSuggestResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Réponse à une requête de suggestion pour les accords d'entreprises")
public class SuggestAccoResponse extends AbstractSuggestResponse {

  /**
   * Liste des resultats de la suggestion
   */
  @Schema(description="Liste des suggestions")
  private List<SuggestAccoValue> results = new ArrayList<>();

  // Accesseurs / Mutateurs

  public List<SuggestAccoValue>  getResults() {
      return results;
  }

  public void setResults(List<SuggestAccoValue> results) {
      this.results = results;
  }

}
