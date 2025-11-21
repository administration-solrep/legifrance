package fr.gouv.lf.engine.api.model.response.suggest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat de recherche de suggestions. Retourne des titres de texte/section/article")
public class SuggestResponse extends AbstractSuggestResponse {

  /**
   * Liste des resultats de la suggestion
   */
  @Schema(description="Liste des suggestions retournées. La clé représente l'id du texte/section/article")
  private List<SuggestValue> results = new ArrayList<>();

  // Accesseurs / Mutateurs

  public List<SuggestValue> getResults() {
      return results;
  }

  public void setResults(List<SuggestValue> results) {
      this.results = results;
  }

}
