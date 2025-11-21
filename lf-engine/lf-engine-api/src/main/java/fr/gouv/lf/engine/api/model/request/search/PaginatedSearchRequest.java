package fr.gouv.lf.engine.api.model.request.search;

import io.swagger.v3.oas.annotations.media.Schema;

import java.beans.Transient;

public class PaginatedSearchRequest extends SearchRequest {

  private static final long serialVersionUID = -1681381346107774618L;

  // Nombre maximal de résultat, limité par ES
  private static final int MAX_RESULT = 10000;

  @Schema(example="1",description="Numéro de la page à consulter")
  private Integer pageNumber = 0;

  @Schema(example="10",description="Nombre d'éléments par page (max 100)")
  private Integer pageSize = 0;

  public Integer getPageNumber() {
      return pageNumber * pageSize <= MAX_RESULT ? pageNumber : MAX_RESULT / pageSize;
  }

  public void setPageNumber(int pageNumber) {
      this.pageNumber = pageNumber;
  }

  public Integer getPageSize() {
      return pageSize;
  }

  public void setPageSize(int pageSize) {
      this.pageSize = pageSize;
  }

  @Transient
  public Object getSort() {
      return null;
  }

}
