package fr.gouv.lf.engine.api.model.request.consult;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

/**
 * Requête de consultation pour un texte Legi qui ne contient que la structure et les métadonnées de base sans contenu (seulement sommaire)
 */
@Schema(description = "Requête de consultation du sommaire d'un texte du fond Legi.")
public class LegiSommaireConsultRequest {

  @Schema(example="LEGITEXT000006071366",description="id OU cid du texte", requiredMode = Schema.RequiredMode.REQUIRED)
  private String textId;

    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = LegifranceDateUtils.DEFAULT_FORMAT,
            timezone = LegifranceDateUtils.DATES_TIMEZONE)
    @Schema(example="2021-04-15", description="Date de consultation", requiredMode = Schema.RequiredMode.REQUIRED)
    private Date date;

    @Schema(example="CODE",description="Nature du texte recherché : CODE, DECRET, ARRETE, LOI, ORDONNANCE...")
    private String nature;


  /**
   * Do not use ! Jackson purpose only.
   */
  public LegiSommaireConsultRequest() {
      super();
  }

  public LegiSommaireConsultRequest(String textId, Date date, String nature) {
      this.textId = textId;
      this.date = date;
      this.nature = nature;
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

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }
}
