package fr.gouv.lf.engine.api.model.response.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet décrivant la version d'un texte")
public class SearchTitle {

  @Schema(description="Identifiant du texte")
  private String id;

  @Schema(description="Chronical ID du texte", example="LEGITEXT000006070721")
  private String cid;

  @Schema(description="Titre", example="Code civil")
  private String title;

  @Schema(description="Etat juridique de la version")
  private String legalStatus;

  // TODO TNR SUR CET OBJET
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de début de la version")
  private Date startDate;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de fin de la version")
  private Date endDate;

  @Schema(description="Nature du texte")
  private String nature;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getLegalStatus() {
      return legalStatus;
  }

  public void setLegalStatus(String legalStatus) {
      this.legalStatus = legalStatus;
  }

  public Date getStartDate() {
      return startDate;
  }

  public void setStartDate(Date startDate) {
      this.startDate = startDate;
  }

  public Date getEndDate() {
      return endDate;
  }

  public void setEndDate(Date endDate) {
      this.endDate = endDate;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

}
