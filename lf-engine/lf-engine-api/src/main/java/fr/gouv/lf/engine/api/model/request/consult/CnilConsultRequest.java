package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "requête de consultation d'un texte CNIL")
public class CnilConsultRequest {


  @Schema(description="Identifiant du texte",
                    example="CNILTEXT000017652361",requiredMode= Schema.RequiredMode.REQUIRED)
  private String textId;


  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
  private String searchedString;

  public CnilConsultRequest() {
      super();
  }

  public CnilConsultRequest(String textId) {
      super();
      this.textId = textId;
  }

  public CnilConsultRequest(String textId,String searchedString) {
        super();
        this.textId = textId;
        this.searchedString = searchedString;
    }

  public String getTextId() {
      return textId;
  }

  public void setTextId(String textId) {
      this.textId = textId;
  }

  public String getSearchedString() {
    return searchedString;
  }

  public void setSearchedString(String searchedString) {
    this.searchedString = searchedString;
  }
}
