package fr.gouv.lf.www.list.dto;

import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResultContainerBodmrDTO {

  /**
   * Liste des resultats de la recherche
   */
  private List<ListResultDTO> results = new ArrayList<>();

  /**
   * Liste des facettes associées à la recherche
   */
  private Map<String, FacetDTO> facets = new HashMap<>();

  private List<FileDTO> fileDTO = new ArrayList<>();
  /**
   * Nombre total de résultats pour la recherche (c.a.d. hors pagination)
   */
  private long totalResultNumber;

  // Accesseurs / Mutateurs

  public List<FileDTO> getFileDTO() {
      return fileDTO;
  }

  public void setFileDTO(List<FileDTO> fileDTO) {
      this.fileDTO = fileDTO;
  }

  public List<ListResultDTO> getResults() {
      return results;
  }

  public void setResults(List<ListResultDTO> results) {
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

}
