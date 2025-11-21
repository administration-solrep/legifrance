package fr.gouv.lf.pipeline.injector.model.structure;

import java.util.Date;

public class StructureVersionLienTexteXml {

  private String id;
  private String version;
  private Date dateDebut;
  private Date dateFin;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getVersion() {
      return version;
  }

  public void setVersion(String version) {
      this.version = version;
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
