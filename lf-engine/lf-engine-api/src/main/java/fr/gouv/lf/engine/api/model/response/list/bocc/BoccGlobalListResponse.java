package fr.gouv.lf.engine.api.model.response.list.bocc;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.engine.api.model.response.Response;

/**
 * TODO JAVADOC etc
 *
 * @author legifrance
 *
 */
public class BoccGlobalListResponse extends Response {

  private List<EsParutionBocc> results = new ArrayList<>();
  private long totalResultNumber;
  private long totalResultBocc;
  private long totalResultIdcc;

  public long getTotalResultNumber() {
    return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
    this.totalResultNumber = totalResultNumber;
  }

  public List<EsParutionBocc> getResults() {
    return results;
  }

  public void setResults(List<EsParutionBocc> results) {
    this.results = results;
  }

  public long getTotalResultIdcc() {
    return totalResultIdcc;
  }

  public void setTotalResultIdcc(long totalResultIdcc) {
    this.totalResultIdcc = totalResultIdcc;
  }

  public long getTotalResultBocc() {
    return totalResultBocc;
  }

  public void setTotalResultBocc(long totalResultBocc) {
    this.totalResultBocc = totalResultBocc;
  }

}
