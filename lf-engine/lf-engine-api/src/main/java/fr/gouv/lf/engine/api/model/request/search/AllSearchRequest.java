package fr.gouv.lf.engine.api.model.request.search;

import java.util.List;

import fr.gouv.lf.commons.impl.enums.EsIndexEnum;

public class AllSearchRequest extends PaginatedSearchRequest {

  /**
   *
   */
  private static final long serialVersionUID = 1L;
  private List<EsIndexEnum> indexes;

  public List<EsIndexEnum> getIndexes() {
      return indexes;
  }

  public void setIndexes(List<EsIndexEnum> indexes) {
      this.indexes = indexes;
  }

}
