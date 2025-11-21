package fr.gouv.lf.engine.api.model.response.list;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant un résultat de code")
public class CodeListResult {

  @Schema(example="LEGITEXT000006070721",description="Identifiant unique")
  private String id;

  @Schema(example="LEGITEXT000006070721",description="Chronical ID")
  private String cid;

  @Schema(example="VIGUEUR",description="Etat juridique")
  private String etat;

  @Schema(example="Code civil",description="Titre du code")
  private String titre;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de début")
  private Date dateDebut;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de fin")
  private Date dateFin;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Dernière date de mise à jour")
  private Date lastUpdate;

  private String pdfFileName;
  private String pdfFileSize;
  private String pdfFilePath;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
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

  public Date getLastUpdate() {
      return lastUpdate;
  }

  public void setLastUpdate(Date lastUpdate) {
      this.lastUpdate = lastUpdate;
  }

public String getPdfFileName() {
  return pdfFileName;
}

public void setPdfFileName(String pdfFileName) {
  this.pdfFileName = pdfFileName;
}

public String getPdfFileSize() {
  return pdfFileSize;
}

public void setPdfFileSize(String pdfFileSize) {
  this.pdfFileSize = pdfFileSize;
}

public String getPdfFilePath() {
  return pdfFilePath;
}

public void setPdfFilePath(String pdfFilePath) {
  this.pdfFilePath = pdfFilePath;
}

}
