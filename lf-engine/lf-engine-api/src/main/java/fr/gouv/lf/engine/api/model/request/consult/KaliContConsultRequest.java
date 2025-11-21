package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "Requête de consultation d'une convention collective")
public class KaliContConsultRequest implements Serializable{

  private static final long serialVersionUID = -8741239538616311454L;

  @Schema(example="KALICONT000005635384",description="Identifiant de la convention collective ou son numéro IDCC", requiredMode = Schema.RequiredMode.REQUIRED)
  private String id;

  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
  private String searchedString;

  public KaliContConsultRequest() {
    super();
  }

  public KaliContConsultRequest(String id) {
    super();
    this.id = id;
  }

  public KaliContConsultRequest(String id,String searcheString) {
    super();
    this.id = id;
    this.searchedString = searcheString;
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
