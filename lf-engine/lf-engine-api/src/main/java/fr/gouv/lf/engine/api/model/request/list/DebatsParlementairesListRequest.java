package fr.gouv.lf.engine.api.model.request.list;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Requete utilisee pour lister les debats parlementaires.
 *
 * @author Sopra-Steria
 *
 */
public class DebatsParlementairesListRequest extends PaginatedListRequest {
  @Schema(type = "List", example = "AN")
  private List<String> typesPublication = new ArrayList<>();

  @Schema(example = "DEBAT_PARLEMENTAIRE_DESC")
  private String sortValue;

  @Schema(example = "ID_DESC")
  private String secondSortValue;

  @Schema(example = "01/01/2020 > 31/01/2020")
  private String dateParution;

  public DebatsParlementairesListRequest() {
    super();
  }

  public DebatsParlementairesListRequest(PaginatedListRequest request) {
    super.setPageNumber(request.getPageNumber());
    super.setPageSize(request.getPageSize());
  }

  @Override
  public DebatsParlementairesListRequest copy() {
    PaginatedListRequest paginatedRequest = super.copy();
    DebatsParlementairesListRequest request = new DebatsParlementairesListRequest(paginatedRequest);
    request.setDateParution(this.dateParution);
    request.setSortValue(this.sortValue);
    request.setSecondSortValue(this.secondSortValue);
    request.setTypesPublication(this.typesPublication);
    return request;
  }

  public List<String> getTypesPublication() {
    return typesPublication;
  }

  public void setTypesPublication(List<String> typesPublication) {
    this.typesPublication = typesPublication;
  }

  public String getSortValue() {
    return sortValue;
  }

  public void setSortValue(String sortValue) {
    this.sortValue = sortValue;
  }

  public String getSecondSortValue() {
    return secondSortValue;
  }

  public void setSecondSortValue(String secondSortValue) {
    this.secondSortValue = secondSortValue;
  }

  public String getDateParution() {
    return dateParution;
  }

  public void setDateParution(String dateParution) {
    this.dateParution = dateParution;
  }



}
