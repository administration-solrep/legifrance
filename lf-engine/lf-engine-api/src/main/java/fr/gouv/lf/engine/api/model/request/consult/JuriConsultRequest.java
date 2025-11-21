package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "requête de consultation d'un texte de Jurisprudence judiciaire")
public class JuriConsultRequest {


  @Schema(description="Identifiant du texte", example="JURITEXT000037999394",requiredMode = Schema.RequiredMode.REQUIRED)
  private String textId;

  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
  private String searchedString;

  public JuriConsultRequest() {
      super();
  }

  public JuriConsultRequest(String textId) {
      super();
      this.textId = textId;
  }

  public JuriConsultRequest(String textId,String searchedString) {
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
