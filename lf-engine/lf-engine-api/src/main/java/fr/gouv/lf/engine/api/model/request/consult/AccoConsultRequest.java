package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "Requête de consultation d'un accord d'entreprise")
public class AccoConsultRequest implements Serializable{

  private static final long serialVersionUID = -8741239538616311454L;

  @Schema(example="ACCOTEXT000037731479",description="Identifiant de l'accord d'entreprise", requiredMode = Schema.RequiredMode.REQUIRED)
  private String id;

  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
    private String searchedString;

  public AccoConsultRequest() {
    super();
  }

  public AccoConsultRequest(String id) {
    super();
    this.id = id;
  }

  public AccoConsultRequest(String id,String searchString) {
    super();
    this.id = id;
    this.searchedString = searchString;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getSearchedString() {
    return searchedString;
  }

  public void setSearchedString(String searchedString) {
    this.searchedString = searchedString;
  }


}
