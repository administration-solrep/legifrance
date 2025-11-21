package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 *
 * @author legifrance
 *
 */
@Schema(description = "Requête de consultation d'un JORF à partir de son NOR.")
public class JorfConsultWithNorRequest {

  @Schema(example = "MAEJ9830052D", description = "NOR", requiredMode = Schema.RequiredMode.REQUIRED)
  private String nor;

  public JorfConsultWithNorRequest() {
    super();
  }

  public JorfConsultWithNorRequest(String nor) {
    super();
    this.nor = nor;
  }

  public String getNor() {
    return nor;
  }

  public void setNor(String nor) {
    this.nor = nor;
  }

}
