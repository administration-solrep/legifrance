package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * Requête de consultation pour un Code
 */
@Schema(description = "requête de consultation d'un texte du fonds CODE.")
public class CodeConsultRequest extends LegiConsultRequest {

  @Schema(description="Chronical ID de la section a consulter",example="LEGISCTA000006112861", requiredMode = Schema.RequiredMode.REQUIRED)
  private String sctCid;

  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
  private String searchedString;

  @Schema(description="si la section à consulter est abrogée",example="true")
  private boolean isAbrogated;

  /**
   * Do not use ! Jackson purpose only.
   */
  public CodeConsultRequest() {
      super();
  }

  public CodeConsultRequest(String textId, Date date) {
      super(textId, date);
  }

  public CodeConsultRequest(String textId, Date date, String sctCid) {
      super(textId, date);
      this.sctCid = sctCid;
      this.isAbrogated = false;
  }

  public CodeConsultRequest(String textId, Date date, String sctCid, String searchedString) {
        super(textId, date);
        this.sctCid = sctCid;
        this.searchedString = searchedString;
        this.isAbrogated = false;
    }

  public String getSctCid() {
      return sctCid;
  }

  public void setSctCid(String sctCid) {
      this.sctCid = sctCid;
  }

  public String getSearchedString() {
    return searchedString;
  }

  public void setSearchedString(String searchedString) {
    this.searchedString = searchedString;
  }

  public boolean isAbrogated() {
    return isAbrogated;
  }

  public void setAbrogated(boolean isAbrogated) {
    this.isAbrogated = isAbrogated;
  }


}
