package fr.gouv.lf.pipeline.injector.model.qr;

import java.util.Date;

public class Ministere {
  private Boolean actif;
  private String id;
  private String titreMinistereJO;
  private String intituleMinistre;
  private String titreMinistre;

  public String getTitreNiveau() {
      return titreNiveau;
  }

  public void setTitreNiveau(String titreNiveau) {
      this.titreNiveau = titreNiveau;
  }

  private String titreNiveau;
  private Integer ordre;

  // TODO
  private Date dateChangAttrib; // 2018-01-16

  public Boolean getActif() {
      return actif;
  }

  public void setActif(Boolean actif) {
      this.actif = actif;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitreMinistereJO() {
      return titreMinistereJO;
  }

  public void setTitreMinistereJO(String titreMinistereJO) {
      this.titreMinistereJO = titreMinistereJO;
  }

  public String getIntituleMinistre() {
      return intituleMinistre;
  }

  public void setIntituleMinistre(String intituleMinistre) {
      this.intituleMinistre = intituleMinistre;
  }

  public String getTitreMinistre() {
      return titreMinistre;
  }

  public void setTitreMinistre(String titreMinistre) {
      this.titreMinistre = titreMinistre;
  }

  public Integer getOrdre() {
      return ordre;
  }

  public void setOrdre(Integer ordre) {
      this.ordre = ordre;
  }

  public Date getDateChangAttrib() {
      return dateChangAttrib;
  }

  public void setDateChangAttrib(Date dateChangAttrib) {
      this.dateChangAttrib = dateChangAttrib;
  }

}
