package fr.gouv.lf.engine.api.model.request.chrono;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * Requête de consultation d'un chronolegi
 */
@Schema(description = "requête de consultation d'un chronolegi. "
      + "Le Chronolegi complet du texte est retourné cependant, seulement la période startYear<=>endYear aura le détail des versions chargé.")
public class ChronoLegiTextRequest {

  @Schema(example="LEGITEXT000006070721",description="Chronical ID du texte", requiredMode = Schema.RequiredMode.REQUIRED)
  private String textCid;

  @Schema(example="2015",description="Année de début de chargement des détails", requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer startYear;

  @Schema(example="2018",description="Année de fin de chargement des détails", requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer endYear;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.DEFAULT_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15",description="Date de référence", requiredMode = Schema.RequiredMode.REQUIRED)
  private Date dateConsult;

  /**
   * Do not use ! Jackson purpose only.
   */
  public ChronoLegiTextRequest() {
      super();
  }

  public ChronoLegiTextRequest(String textCid) {
      this.textCid = textCid;
  }

  public ChronoLegiTextRequest(String textCid, Integer startYear, Integer endYear, Date dateConsult) {
      this.textCid = textCid;
      this.endYear = endYear;
      this.startYear = startYear;
      this.dateConsult = dateConsult;
  }

  public String getTextCid() {
      return textCid;
  }

  public void setTextCid(String textCid) {
      this.textCid = textCid;
  }

  public Integer getStartYear() {
      return startYear;
  }

  public void setStartYear(Integer startYear) {
      this.startYear = startYear;
  }

  public Integer getEndYear() {
      return endYear;
  }

  public void setEndYear(Integer endYear) {
      this.endYear = endYear;
  }

  public Date getDateConsult() {
      return dateConsult;
  }

  public void setDateConsult(Date dateConsult) {
      this.dateConsult = dateConsult;
  }
}
