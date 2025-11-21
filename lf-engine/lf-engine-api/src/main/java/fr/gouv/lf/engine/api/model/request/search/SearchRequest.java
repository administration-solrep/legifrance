package fr.gouv.lf.engine.api.model.request.search;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.Date;

public class SearchRequest implements ISearchRequest, Serializable {

  private static final long serialVersionUID = -7513164043618616449L;

  @Schema(example="mariage",description="Texte à rechercher")
  private String searchText;

  @Schema(example="1538352000000",description="Date de référence")
  private Date date;

  @Schema(example="true",description="Activer/Désactiver le highlight, dans la réponse, du texte recherché")
  private boolean highlightActivated = true;

  @Override
  public String getSearchText() {
      return searchText;
  }

  public void setSearchText(String searchText) {
      this.searchText = searchText;
  }

  @Override
  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

  public boolean isHighlightActivated() {
      return highlightActivated;
  }

  public void setHighlightActivated(boolean highlightResults) {
      this.highlightActivated = highlightResults;
  }

}
