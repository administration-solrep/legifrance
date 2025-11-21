package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête paginée pour lister les textes des conventions collectives")
public class ConventionsListResponse extends Response {

  @Schema(description="Liste des résultats de la page")
  private List<ConventionsListResult> results = new ArrayList<>();

  @Schema(description="Facette listant les mots clés")
  private Facet moteCles;

  @Schema(description="Facette listant les différents états juridiques")
  private Facet legalStatus;

  @Schema(description="Facette listant les différents type de Texte")
  private Facet typeTexte;

  @Schema(example="12",description="Nombre de résultats")
  private long totalResultNumber;

  // Accesseurs / Mutateurs

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

  public List<ConventionsListResult> getResults() {
      return results;
  }

  public Facet getMoteCles() {
      return moteCles;
  }

  public void setMoteCles(Facet moteCles) {
      this.moteCles = moteCles;
  }

  public Facet getLegalStatus() {
      return legalStatus;
  }

  public void setLegalStatus(Facet legalStatus) {
      this.legalStatus = legalStatus;
  }

  public Facet getTypeTexte() {
    return typeTexte;
  }

  public void setTypeTexte(Facet typeTexte) {
    this.typeTexte = typeTexte;
  }



}
