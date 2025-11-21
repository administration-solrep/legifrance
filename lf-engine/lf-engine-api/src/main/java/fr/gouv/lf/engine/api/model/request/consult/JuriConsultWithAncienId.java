package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Requête de consultation pour un texte des fonds JURI avec ancienId
 */
@Schema(description = "requête de consultation d'un texte du fonds JURI avec ancien ID")
public class JuriConsultWithAncienId {

  @Schema(example = "JG_L_2006_09_000000269553", description = "Ancien Id afin de consulter un texte des fonds JURI")
  private String ancienId;

  public JuriConsultWithAncienId() {
    super();
  }

  public JuriConsultWithAncienId(String ancienId) {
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
