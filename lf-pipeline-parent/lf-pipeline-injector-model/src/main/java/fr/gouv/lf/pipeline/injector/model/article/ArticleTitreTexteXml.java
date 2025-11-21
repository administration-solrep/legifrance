package fr.gouv.lf.pipeline.injector.model.article;

import java.util.Date;

public class ArticleTitreTexteXml {

  private String id;
  private String titre;
  private String titreLong;
  private String etat;
  private Date dateDebut;
  private Date dateFin;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitreLong() {
      return titreLong;
  }

  public void setTitreLong(String titreLong) {
      this.titreLong = titreLong;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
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

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

}
