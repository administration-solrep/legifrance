package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "Requête de consultation d'un texte d'une convention collective")
public class KaliTextConsultRequest implements Serializable{

  private static final long serialVersionUID = -8741239538616311454L;

  @Schema(example="KALITEXT000005677408",description="Identifiant du texte ou d'un de ses éléments enfants (section/article)", requiredMode = Schema.RequiredMode.REQUIRED)
  private String id;

  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
  private String searchedString;

  public KaliTextConsultRequest() {
    super();
  }

  public KaliTextConsultRequest(String id) {
    super();
    this.id = id;
  }

  public KaliTextConsultRequest(String id,String searchedString) {
    super();
    this.id = id;
    this.searchedString = searchedString;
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
