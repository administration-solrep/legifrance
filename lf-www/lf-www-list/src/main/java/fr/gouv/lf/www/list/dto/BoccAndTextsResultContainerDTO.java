package fr.gouv.lf.www.list.dto;

public class BoccAndTextsResultContainerDTO extends ResultContainerDTO {

  /**
   * Nombre total des BOCC pour la pagination
   */
  private long totalResultNumberBOCC;

  /**
   * Nombre total des BOCC pour la recherche
   */
  private long totalResultNumberIDCC;

  public long getTotalResultNumberBOCC() {
    return totalResultNumberBOCC;
  }

  public void setTotalResultNumberBOCC(long totalResultNumberBOCC) {
    this.totalResultNumberBOCC = totalResultNumberBOCC;
  }

  public long getTotalResultNumberIDCC() {
    return totalResultNumberIDCC;
  }

  public void setTotalResultNumberIDCC(long totalResultNumberIDCC) {
    this.totalResultNumberIDCC = totalResultNumberIDCC;
  }

}
