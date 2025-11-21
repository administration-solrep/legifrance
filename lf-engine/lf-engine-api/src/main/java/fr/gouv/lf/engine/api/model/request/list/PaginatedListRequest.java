package fr.gouv.lf.engine.api.model.request.list;

import io.swagger.v3.oas.annotations.media.Schema;

public class PaginatedListRequest {

  // Nombre maximal de résultat, limité par ES
  private static final int MAX_RESULT = 10000;

  @Schema(requiredMode= Schema.RequiredMode.REQUIRED,example="1",description="Numéro de la page à consulter")
  private Integer pageNumber = 0;
  @Schema(requiredMode= Schema.RequiredMode.REQUIRED,example="10",description="Nombre de résultats par page (max 100)")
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

  public PaginatedListRequest copy() {
      PaginatedListRequest request = new PaginatedListRequest();
      request.setPageNumber(this.pageNumber);
      request.setPageSize(this.pageSize);
      return request;
  }

}
