package fr.gouv.lf.engine.api.model.request.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Requête de récupération de la version d'un texte (et d'une section) la plus proche d'une date demandée")
public class SearchCanonicalVersionRequest {

  @Schema(description="Chronical ID du texte", requiredMode= Schema.RequiredMode.REQUIRED, example="LEGITEXT000006070721")
  private String cidText;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.DEFAULT_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15", description="Date de référence pour la recherche", requiredMode= Schema.RequiredMode.REQUIRED)
  private Date date;

  @Schema(description="Chronical ID de la section", example="LEGISCTA000006117894")
  private String cidSection;

  public String getCidText() {
      return cidText;
  }

  public void setCidText(String cidText) {
      this.cidText = cidText;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

  public String getCidSection() {
      return cidSection;
  }

  public void setCidSection(String cidSection) {
      this.cidSection = cidSection;
  }

}
