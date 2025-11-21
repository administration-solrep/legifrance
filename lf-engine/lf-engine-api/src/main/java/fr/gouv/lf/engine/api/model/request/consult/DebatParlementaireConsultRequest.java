package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "Requête de consultation d'un débat parlementaire")
public class DebatParlementaireConsultRequest implements Serializable{

  private static final long serialVersionUID = 8941158849098698990L;

  @Schema(example="AN_2020-090.pdf",description="Identifiant du débat parlementaire", requiredMode = Schema.RequiredMode.REQUIRED)
  private String id;

  public DebatParlementaireConsultRequest() {
    super();
  }

  public DebatParlementaireConsultRequest(String id) {
    super();
    this.id = id;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }


}
