package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "requête de consultation d'un texte JORF")
public class JorfConsultRequest {

  @Schema(example="JORFTEXT000033736934",description="Chronical ID de l'élément", requiredMode = Schema.RequiredMode.REQUIRED)
  private String textCid;

  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
  private String searchedString;

  public JorfConsultRequest() {
    super();
  }

  public JorfConsultRequest(String textCid) {
    super();
    this.textCid = textCid;
  }

  public JorfConsultRequest(String textCid, String searchedString) {
    super();
    this.textCid        = textCid;
    this.searchedString = searchedString;
  }

  public String getTextCid() {
    return textCid;
  }

  public void setTextCid(String textCid) {
    this.textCid = textCid;
  }

  public String getSearchedString() {
    return searchedString;
  }

  public void setSearchedString(String searchedString) {
    this.searchedString = searchedString;
  }

}
