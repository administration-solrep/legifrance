package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation pour un Code avec ancienId
 */
@Schema(description = "requête de consultation d'un texte du fonds CODE avec ancien ID")
public class CodeConsultWithAncienId {

  @Schema(example = "CASSURAL", description = "Ancien Id afin de consulter un code")
  private String ancienId;

  public CodeConsultWithAncienId() {
    super();
  }

  public CodeConsultWithAncienId(String ancienId) {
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
