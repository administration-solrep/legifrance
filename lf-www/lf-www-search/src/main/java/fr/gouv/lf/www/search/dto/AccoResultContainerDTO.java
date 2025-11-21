package fr.gouv.lf.www.search.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.www.shared.dto.FacetDTO;

public class AccoResultContainerDTO {

  /**
   * Liste des resultats de la recherche
   */
  private List<AccoResultDTO> results = new ArrayList<>();

  /**
   * Liste des facettes associées à la recherche
   */
  private Map<String, FacetDTO> facets = new HashMap<>();

  /**
   * Nombre total de résultats pour la recherche (c.a.d. hors pagination)
   */
  private long totalResultNumber;

  /**
   * Type de pagination retournée par engine
   *
   * @see TypePagination
   */
  private TypePagination typePagination;
  // Accesseurs / Mutateurs

  public List<AccoResultDTO> getResults() {
      return results;
  }

  public void setResults(List<AccoResultDTO> results) {
      this.results = results;
  }

  public Map<String, FacetDTO> getFacets() {
      return facets;
  }

  public void setFacets(Map<String, FacetDTO> facets) {
      this.facets = facets;
  }

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

  public TypePagination getTypePagination() {
      return typePagination;
  }

  public void setTypePagination(TypePagination typePagination) {
      this.typePagination = typePagination;
  }

}
