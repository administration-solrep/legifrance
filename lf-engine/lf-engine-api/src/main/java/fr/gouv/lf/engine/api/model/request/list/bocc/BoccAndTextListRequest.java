package fr.gouv.lf.engine.api.model.request.list.bocc;


import fr.gouv.lf.engine.api.model.request.list.PaginatedListRequest;

public class BoccAndTextListRequest extends PaginatedListRequest {


  private String intervalPublication;
  private String sortValue;
  private String idcc;
  private String titre;


  public BoccAndTextListRequest() {
    super();
  }

  public BoccAndTextListRequest(String intervalPublication, String idcc, String titre, String sortValue) {
    super();
    this.intervalPublication = intervalPublication;
    this.sortValue = sortValue;
    this.titre = titre;
  }

  /**
   *
   * @return
   */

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

  public String getIdcc() {
    return idcc;
  }

  public void setIdcc(String idcc) {
    this.idcc = idcc;
  }

  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }


}
