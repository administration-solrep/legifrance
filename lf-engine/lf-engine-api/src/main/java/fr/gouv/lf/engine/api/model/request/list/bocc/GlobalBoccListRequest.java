package fr.gouv.lf.engine.api.model.request.list.bocc;

import fr.gouv.lf.engine.api.model.request.list.PaginatedListRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

public class GlobalBoccListRequest extends PaginatedListRequest {

  @Schema(example = "01/01/2020 > 31/01/2020")
  private String intervalPublication;

  @Schema(example = "CCO20190051")
  private String idGlobalBocc;

  @Schema(example = "BOCC_SORT_ASC")
  private String sortValue;

  public GlobalBoccListRequest() {
    super();
  }

  public GlobalBoccListRequest(String intervalPublication, String idGlobalBocc, String sortValue) {
    super();
    this.intervalPublication = intervalPublication;
    this.idGlobalBocc = idGlobalBocc;
    this.sortValue = sortValue;
  }

  public boolean isSearchForSingleGlobalBocc() {
    return StringUtils.isNotEmpty(this.idGlobalBocc);
  }

  public String getIntervalPublication() {
    return intervalPublication;
  }

  public void setIntervalPublication(String intervalPublication) {
    this.intervalPublication = intervalPublication;
  }

  public String getIdGlobalBocc() {
    return idGlobalBocc;
  }

  public void setIdGlobalBocc(String idGlobalBocc) {
    this.idGlobalBocc = idGlobalBocc;
  }

  public String getSortValue() {
    return sortValue;
  }

  public void setSortValue(String sortValue) {
    this.sortValue = sortValue;
  }

}
