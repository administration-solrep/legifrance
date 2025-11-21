package fr.gouv.lf.engine.api.model.response.list;

import java.util.List;

import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;

public class ListBoccResponse extends Response {

  private Facet departmentFacet;
  private List<EsParutionBocc> results;
  private long totalResultNumber;

  public Facet getDepartmentFacet() {
    return departmentFacet;
  }

  public void setDepartmentFacet(Facet departmentFacet) {
    this.departmentFacet = departmentFacet;
  }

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

}
