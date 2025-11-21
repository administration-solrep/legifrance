package fr.gouv.lf.engine.api.model.response.list.bocc;

import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête pour lister les bulletins officiels des conventions collectives.")
public class BoccListResponse extends Response {

  @Schema(description = "Liste des résultats de la page")
  private List<EsParutionBocc> results = new ArrayList<>();

  @Schema(description = "Nombre total de résultats")
  private long totalResultNumber;

  @Schema(description = "Facette listant les émetteurs des BOCC (AGR ou TRA)")
  private Facet departments;

  @Schema(description = "Facette listant les IDCCs relatifs aux textes BOCC")
  private Facet idccs;

  public List<EsParutionBocc> getResults() {
    return results;
  }

  public void setResults(List<EsParutionBocc> results) {
    this.results = results;
  }

  public long getTotalResultNumber() {
    return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
    this.totalResultNumber = totalResultNumber;
  }

  public Facet getDepartments() {
    return departments;
  }

  public void setDepartments(Facet departments) {
    this.departments = departments;
  }

  public Facet getIdccs() {
    return idccs;
  }

  public void setIdccs(Facet idccs) {
    this.idccs = idccs;
  }

}
