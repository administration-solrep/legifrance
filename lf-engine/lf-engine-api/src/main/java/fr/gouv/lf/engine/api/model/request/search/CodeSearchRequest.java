package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.List;

public class CodeSearchRequest extends PaginatedSearchRequest {

  private static final long serialVersionUID = -8576163440015905764L;

  private List<String> nomsCode = new ArrayList<>();

  private String numArticle;

  public List<String> getNomsCode() {
      return nomsCode;
  }

  public String getNumArticle() {
      return numArticle;
  }

  public void setNumArticle(String numArticle) {
      this.numArticle = numArticle;
  }

}
