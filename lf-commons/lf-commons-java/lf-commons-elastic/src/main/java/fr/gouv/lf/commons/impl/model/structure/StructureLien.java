package fr.gouv.lf.commons.impl.model.structure;

import java.util.Date;

public abstract class StructureLien {

  public StructureLien() {
      super();
  }

  private String id;
  private String url;
  private Date dateDebut;
  private Date dateFin;
  private String etat;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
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

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

}
