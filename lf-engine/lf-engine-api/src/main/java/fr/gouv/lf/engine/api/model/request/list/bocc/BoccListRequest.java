package fr.gouv.lf.engine.api.model.request.list.bocc;

import fr.gouv.lf.engine.api.model.request.list.PaginatedListRequest;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Modele portant les criteres de recherche des textes globaux et unitaires des BOCCs.
 *
 * @author Sopra-Steria.
 */
public class BoccListRequest extends PaginatedListRequest {

  // Parametres de recherche pour les textes globaux des BOCCs.
  @Schema(example = "01/01/2020 > 31/01/2020")
  private String intervalPublication;
  private boolean isSearchForGlobalBocc;

  // Parametres de recherche specifiques aux textes unitaires des BOCCs.
  @Schema(example = "CCO20190051")
  private String idMainBocc;

  @Schema(type = "List", example = "Ministère chargé du travail")
  private List<String> departments = new ArrayList<>();

  @Schema(type = "List", example = "1880")
  private List<String> idccs = new ArrayList<>();
  private boolean isSearchForTextsBocc;
  private String  titre;

  // Parametres generiques.
  @Schema(example = "BOCC_SORT_DESC")
  private String sortValue;

  public BoccListRequest() {
    super();
  }

  public BoccListRequest(String intervalPublication, String sortValue, String idMainBocc) {
    super();
    this.intervalPublication = intervalPublication;
    this.sortValue = sortValue;
    this.idMainBocc = idMainBocc;
  }

  public String getIntervalPublication() {
    return intervalPublication;
  }

  public void setIntervalPublication(String intervalPublication) {
    this.intervalPublication = intervalPublication;
  }

  public String getSortValue() {
    return sortValue;
  }

  public void setSortValue(String sortValue) {
    this.sortValue = sortValue;
  }

  public String getIdMainBocc() {
    return idMainBocc;
  }

  public void setIdMainBocc(String idMainBocc) {
    this.idMainBocc = idMainBocc;
  }

  public List<String> getDepartments() {
    return departments;
  }

  public void setDepartments(List<String> departments) {
    this.departments = departments;
  }

  public List<String> getIdccs() {
    return idccs;
  }

  public void setIdccs(List<String> idccs) {
    this.idccs = idccs;
  }

  public boolean isSearchForGlobalBocc() {
    return isSearchForGlobalBocc;
  }

  public void setSearchForGlobalBocc(boolean isSearchForGlobalBocc) {
    this.isSearchForGlobalBocc = isSearchForGlobalBocc;
  }

  public boolean isSearchForTextsBocc() {
    return isSearchForTextsBocc;
  }

  public void setSearchForTextsBocc(boolean isSearchForTextsBocc) {
    this.isSearchForTextsBocc = isSearchForTextsBocc;
  }

  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }

}
