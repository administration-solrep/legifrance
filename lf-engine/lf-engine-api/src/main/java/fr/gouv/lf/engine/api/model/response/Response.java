/**
 *
 */
package fr.gouv.lf.engine.api.model.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Attributs communs à tous les objets de transport
 */
public abstract class Response {

  /**
   * Temps d'éxécution de la recherche
   */
  @Schema(description="Temps d'exécution")
  private long executionTime;

  public long getExecutionTime() {
      return executionTime;
  }

  public void setExecutionTime(long executionTime) {
      this.executionTime = executionTime;
  }

}
