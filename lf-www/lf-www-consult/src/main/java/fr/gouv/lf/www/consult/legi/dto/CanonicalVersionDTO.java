package fr.gouv.lf.www.consult.legi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

public class CanonicalVersionDTO {

  String cid;

  @Schema(example="961632000000",description="Date de début de la version de l'article")
  private Date dateDebut;

  @Schema(example="32472144000000",description="Date de fin de la version de l'article")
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
