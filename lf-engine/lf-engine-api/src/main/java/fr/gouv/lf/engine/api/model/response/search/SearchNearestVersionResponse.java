package fr.gouv.lf.engine.api.model.response.search;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Résultat d'une requête de récupération de la version la plus proche d'un texte en fonction d'une date")
public class SearchNearestVersionResponse {

  @Schema(description="Données sur la version d'un texte")
  private SearchTitle title;

  @Schema(description="Titre de la version de la section trouvée si une section est recherchée",
                    example="Titre Ier : De la distinction des biens")
  private String sectionTitle;

  public SearchTitle getTitle() {
      return title;
  }

  public void setTitle(SearchTitle title) {
      this.title = title;
  }

  public String getSectionTitle() {
      return sectionTitle;
  }

  public void setSectionTitle(String sectionTitle) {
      this.sectionTitle = sectionTitle;
  }


}
