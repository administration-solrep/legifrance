package fr.gouv.lf.engine.api.model.request.suggest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "Requête de suggestion d'une recherche textuelle")
public class SuggestRequest implements Serializable {

  private static final long serialVersionUID = 4818973617443270346L;

  @Schema(description="Texte à rechercher",example="mariage")
  private String searchText;

  public String getSearchText() {
      return searchText;
  }

  public void setSearchText(String searchText) {
      this.searchText = searchText;
  }

}
