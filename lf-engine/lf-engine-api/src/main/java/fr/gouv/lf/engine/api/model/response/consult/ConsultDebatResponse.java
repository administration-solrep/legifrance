package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.debat.Debat;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Réponse à une requête de consultation d'un débat parlementaire")
public class ConsultDebatResponse extends ConsultResponse {

  @Schema(description = "Débat parlementaire")
  private Debat debat;

  public Debat getDebat() {
    return debat;
  }

  public void setDebat(Debat debat) {
    this.debat = debat;
  }

}
