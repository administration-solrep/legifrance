package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

public abstract class ConsultResponse extends Response implements IFieldManager {

  @Schema(example="true",description="Identifie si le contenu est référençable par les robots d'indexation")
  protected boolean dereferenced;

  public boolean isDereferenced() {
      return dereferenced;
  }

  public void setDereferenced(boolean dereferenced) {
      this.dereferenced = dereferenced;
  }

}
