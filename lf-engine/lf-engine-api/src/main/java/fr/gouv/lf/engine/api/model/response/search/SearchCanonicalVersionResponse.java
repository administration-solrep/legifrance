package fr.gouv.lf.engine.api.model.response.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Résultat d'une requête de récupération de la version canonique d'un texte en fonction d'une date")
public class SearchCanonicalVersionResponse {

  private static final String DATES_TIMEZONE = "UTC";
  private static final String DAY_DATE_PATTERN = "yyyy-MM-dd";

  @Schema(description="Chronical ID du texte", example="LEGITEXT000006070721")
  private String cid;

  @JsonFormat(
      shape = JsonFormat.Shape.STRING,
      pattern = DAY_DATE_PATTERN,
      timezone = DATES_TIMEZONE)
  @Schema(description="Date de début")
  private Date dateDebut;

  @JsonFormat(
      shape = JsonFormat.Shape.STRING,
      pattern = DAY_DATE_PATTERN,
      timezone = DATES_TIMEZONE)
  @Schema(description="Date de fin")
  private Date dateFin;

  public String getCid() {
    return cid;
  }

  public void setCid(String cid) {
    this.cid = cid;
  }
  
  public Date getDateDebut() {
    return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
    this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
    return dateFin;
  }

  public void setDateFin(Date dateFin) {
    this.dateFin = dateFin;
  }




}
