package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête pour lister les débats parlementaires.")
public class DebatsParlementairesListResponse extends Response {

  @Schema(description = "Facette listant les types de publication")
  private Facet typesPublication;

  @Schema(description = "Liste des résultats de la page")
  private List<Debat> results = new ArrayList<>();

  @Schema(example = "12", description = "Nombre de résultats")
  private long totalResultNumber;

  @Schema(description="Facette listant les types de publications des débats parlementaires")
  private Facet typePublicationFacet;

  @Schema(example = "918,4 Ko", description = "Taille du fichier avec son unité")
  private String displaySize;

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public List<Debat> getResults() {
    return results;
  }

  public void setResults(List<Debat> results) {
    this.results = results;
  }

  public long getTotalResultNumber() {
    return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
    this.totalResultNumber = totalResultNumber;
  }

  public Facet getTypesPublication() {
    return typesPublication;
  }

  public void setTypesPublication(Facet typesPublication) {
    this.typesPublication = typesPublication;
  }

  public Facet getTypePublicationFacet() {
    return typePublicationFacet;
  }

  public void setTypePublicationFacet(Facet typePublicationFacet) {
    this.typePublicationFacet = typePublicationFacet;
  }

}
