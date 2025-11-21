package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation pour un texte du fond CNIL avec ancienId
 */
@Schema(description = "requête de consultation d'un texte du fonds CNIL avec ancien ID")
public class CnilConsultWithAncienId {

  @Schema(example = "MCN97020008A", description = "Ancien Id afin de consulter un texte du fond CNIL")
  private String ancienId;

  public CnilConsultWithAncienId() {
    super();
  }

  public CnilConsultWithAncienId(String ancienId) {
    super();
    this.ancienId = ancienId;
  }

  public String getAncienId() {
    return ancienId;
  }

  public void setAncienId(String ancienId) {
    this.ancienId = ancienId;
  }

}
