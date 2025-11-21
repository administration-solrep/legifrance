package fr.gouv.lf.engine.api.model.response.chrono;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;
import java.util.List;

/**
 * Objet de transport pour les textes consultés
 */
@Schema(description = "Réponse de consultation d'un chronolegi")
public class ChronolegiResponse extends Response {

  @Schema(description="Liste des regroupements d'années")
  private List<RegroupementDTO> regroupements;

  // ChronoDTO
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de publication")
  private Date datePublication;
  /**
   * DO NOT USE ! Serialization purpose only.
   */
  public ChronolegiResponse() {
      // jackson
  }

  public List<RegroupementDTO> getRegroupements() {
      return regroupements;
  }

  public void setRegroupements(List<RegroupementDTO> regroupements) {
      this.regroupements = regroupements;
  }

  public Date getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(Date datePublication) {
      this.datePublication = datePublication;
  }

}
