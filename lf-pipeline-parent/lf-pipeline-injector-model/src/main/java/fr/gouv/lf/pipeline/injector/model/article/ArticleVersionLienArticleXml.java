package fr.gouv.lf.pipeline.injector.model.article;

import java.util.Date;

public class ArticleVersionLienArticleXml {

  private String id;
  private String etat;
  private String version;
  private Date dateDebut;
  private Date dateFin;
  private String numero;
  private Integer ordre;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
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

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }

  public Integer getOrdre() {
      return ordre;
  }

  public void setOrdre(Integer ordre) {
      this.ordre = ordre;
  }

}
