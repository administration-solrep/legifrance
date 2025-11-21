package fr.gouv.lf.engine.api.model.response.suggest;

public abstract class AbstractSuggestResponse {

  /**
   * Temps d'éxécution de la recherche
   */
  private long executionTime;
  /**
   * Nombre total de résultats pour la recherche (c.a.d. hors pagination)
   */
  private long totalResultNumber;

  // Accesseurs / Mutateurs

  public long getExecutionTime() {
      return executionTime;
  }

  public void setExecutionTime(long executionTime) {
      this.executionTime = executionTime;
  }

  public long getTotalResultNumber() {
      return totalResultNumber;
  }

  public void setTotalResultNumber(long totalResultNumber) {
      this.totalResultNumber = totalResultNumber;
  }

}
