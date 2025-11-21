package fr.gouv.lf.engine.api.model.request.consult;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * Requête de consultation pour un texte Legi
 */
@Schema(description = "Requête de consultation d'un texte du fonds Legi.")
public class LegiConsultRequest {

  @Schema(example="LEGITEXT000006075116",description="Chronical ID du texte", requiredMode = Schema.RequiredMode.REQUIRED)
  private String textId;

    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = LegifranceDateUtils.DEFAULT_FORMAT,
            timezone = LegifranceDateUtils.DATES_TIMEZONE)
    @Schema(example="2021-04-15", description="Date de consultation", requiredMode = Schema.RequiredMode.REQUIRED)
  private Date date;

  @Schema(example="constitution 1958",description="Texte de la recherche ayant aboutie à la consultation du texte")
  private String searchedString;

    private boolean isFromSuggest;

  /**
   * Do not use ! Jackson purpose only.
   */
  public LegiConsultRequest() {
      super();
  }

  public LegiConsultRequest(String textId, Date date) {
        this.textId = textId;
        this.date = date;
    }

  public LegiConsultRequest(String textId, Date date,String searchedString) {
      this.textId = textId;
      this.date = date;
      this.searchedString = searchedString;
  }

  public String getTextId() {
      return textId;
  }

  public void setTextId(String textId) {
      this.textId = textId;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

  public String getSearchedString() {
    return searchedString;
  }

  public void setSearchedString(String searchedString) {
    this.searchedString = searchedString;
  }

    public boolean isFromSuggest() {
        return isFromSuggest;
    }

    public void setFromSuggest(boolean fromSuggest) {
        isFromSuggest = fromSuggest;
    }

}
