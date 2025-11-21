package fr.gouv.lf.engine.api.model.response.search;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Objet de transport pour les resultats de recherche
 *
 * @author gsimonet
 *
 */
@Schema(description = "Page des résultats demandée lors d'une recherche paginée")
public class SearchResponseDTO extends Response {

  /**
   * Liste des resultats de la recherche
   */
  @Schema(description="Liste des résultats de la page")
  private List<SearchResult> results = new ArrayList<SearchResult>();

  /**
   * Liste des facettes associées à la recherche
   */
  @Schema(description="Liste des facettes liées")
  private List<Facet> facets = new ArrayList<Facet>();

  /**
   * Nombre total de résultats pour la recherche (c.a.d. hors pagination)
   */
  @Schema(description="Nombre de résultats", example="1560")
  private long totalResultNumber;

  /**
   * Nombre total de résultats pour la recherche (c.a.d. hors pagination)
   */
  private long totalArticleResultNumber;

  @Schema(description="Type de pagination. "
        + "Spécifique pour les recherches dans les articles d'un texte spécifique, dans les autres cas la valeur sera toujours DEFAULT.",
        example="DEFAULT")
  private TypePagination typePagination = TypePagination.DEFAUT;

  @Schema(description="Description fusion")
  private String descriptionFusionHtml;

  // Accesseurs / Mutateurs

  public List<SearchResult> getResults() {
      return results;
  }

  public void setResults(List<SearchResult> results) {
      this.results = results;
  }

  public List<Facet> getFacets() {
      return facets;
  }

  public void setFacets(List<Facet> facets) {
      this.facets = facets;
  }

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

  public long getTotalArticleResultNumber() {
      return totalArticleResultNumber;
  }

  public void setTotalArticleResultNumber(long totalArticleResultNumber) {
      this.totalArticleResultNumber = totalArticleResultNumber;
  }

  public TypePagination getTypePagination() {
      return typePagination;
  }

  public void setTypePagination(TypePagination typePagination) {
      this.typePagination = typePagination;
  }

  public String getDescriptionFusionHtml() {
      return descriptionFusionHtml;
  }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) {
      this.descriptionFusionHtml = descriptionFusionHtml;
  }

}
