package fr.gouv.lf.engine.api.model.request.list;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Requete utilisee pour lister les questions ecrites parlementaires.
 *
 * @author Sopra-Steria
 */
public class QuestionsEcritesParlementairesListRequest extends PaginatedListRequest {

  @Schema(type = "List", example = "AN")
  private List<String> parlementTypes = new ArrayList<>();

  @Schema(example = "QUESTION_ECRITE_PARLEMENTAIRE_DESC")
  private String sortValue;

  @Schema(example = "ID_DESC")
  private String secondSortValue;

  @Schema(example = "01/01/2020 > 31/01/2020")
  private String periodePublication;

  public QuestionsEcritesParlementairesListRequest() {
    super();
  }

  public QuestionsEcritesParlementairesListRequest(PaginatedListRequest request) {
    super.setPageNumber(request.getPageNumber());
    super.setPageSize(request.getPageSize());
  }

  @Override
  public QuestionsEcritesParlementairesListRequest copy() {
    PaginatedListRequest paginatedRequest = super.copy();
    QuestionsEcritesParlementairesListRequest request = new QuestionsEcritesParlementairesListRequest(paginatedRequest);
    request.setPeriodePublication(this.periodePublication);
    request.setSortValue(this.sortValue);
    request.setSecondSortValue(this.secondSortValue);
    request.setParlementTypes(this.parlementTypes);
    return request;
  }

  public List<String> getParlementTypes() {
    return parlementTypes;
  }

  public void setParlementTypes(List<String> parlementTypes) {
    this.parlementTypes = parlementTypes;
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

  public String getPeriodePublication() {
    return periodePublication;
  }

  public void setPeriodePublication(String periodePublication) {
    this.periodePublication = periodePublication;
  }

}
