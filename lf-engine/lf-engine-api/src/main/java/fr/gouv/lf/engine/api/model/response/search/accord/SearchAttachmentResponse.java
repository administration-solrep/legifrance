package fr.gouv.lf.engine.api.model.response.search.accord;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.engine.api.model.response.Response;

public class SearchAttachmentResponse extends Response {

  private List<SearchAttachmentResult> results = new ArrayList<>();

  private long totalResultNumber;

  // Accesseurs / Mutateurs

  public List<SearchAttachmentResult> getResults() {
      return results;
  }

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

}
