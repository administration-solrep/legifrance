package fr.gouv.lf.engine.api.model.response.chrono;

import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Réponse indiquant s'il existe un chronolegi (plusieurs versions) pour le texte.")
public class HasChronolegiResponse extends Response {

  @Schema(description="Indique si un versionning existe", example="true")
  private boolean chronolegiExists;

  /**
   * DO NOT USE ! Serialization purpose only.
   */
  public HasChronolegiResponse() {
      // jackson
  }

  public boolean isChronolegiExists() {
      return chronolegiExists;
  }

  public void setChronolegiExists(boolean chronolegiExists) {
      this.chronolegiExists = chronolegiExists;
  }

}
