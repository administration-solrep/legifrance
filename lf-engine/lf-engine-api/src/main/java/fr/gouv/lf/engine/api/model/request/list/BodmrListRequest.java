package fr.gouv.lf.engine.api.model.request.list;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

public class BodmrListRequest extends PaginatedListRequest {

  @Schema(example="PUBLICATION_DATE_ASC",description="Ordre de tri")
  private String sort;

  @Schema(example="[2016,2017]",description="Liste des années à filtrer")
  private List<String> years = new ArrayList<>();

  public BodmrListRequest() {
    super();
  }

  public BodmrListRequest(PaginatedListRequest request) {
    setPageNumber(request.getPageNumber());
    setPageSize(request.getPageSize());
  }

  public String getSort() {
    return sort;
  }

  public void setSort(String sort) {
    this.sort = sort;
  }

  public List<String> getYears() {
    return years;
  }

}
