package fr.gouv.lf.pipeline.injector.model.coherence;

import fr.gouv.lf.commons.es.intf.IIdentifiable;

public class DetailAnomalieVerification implements IIdentifiable {
  private String idDetailAnomalie;
  private String referenceAnomalie;
  private String idObjet;
  private String cidObjet;
  private String dateDebutObjet;
  private String dateFinObjet;
  private String numeroVersion;
  private String idParent;
  private String cidParent;
  private String dateDebutParent;
  private String dateFinParent;
  private String dateMiseAJour;

  @Override
  public String getId() {
      return this.idDetailAnomalie;
  }

  @Override
  public void setId(String id) {
      this.idDetailAnomalie = id;
  }

  public String getIdDetailAnomalie() {
      return idDetailAnomalie;
  }

  public void setIdDetailAnomalie(String idDetailAnomalie) {
      this.idDetailAnomalie = idDetailAnomalie;
  }

  public String getReferenceAnomalie() {
      return referenceAnomalie;
  }

  public void setReferenceAnomalie(String referenceAnomalie) {
      this.referenceAnomalie = referenceAnomalie;
  }

  public String getIdObjet() {
      return idObjet;
  }

  public void setIdObjet(String idObjet) {
      this.idObjet = idObjet;
  }

  public String getCidObjet() {
      return cidObjet;
  }

  public void setCidObjet(String cidObjet) {
      this.cidObjet = cidObjet;
  }

  public String getDateDebutObjet() {
      return dateDebutObjet;
  }

  public void setDateDebutObjet(String dateDebutObjet) {
      this.dateDebutObjet = dateDebutObjet;
  }

  public String getDateFinObjet() {
      return dateFinObjet;
  }

  public void setDateFinObjet(String dateFinObjet) {
      this.dateFinObjet = dateFinObjet;
  }

  public String getNumeroVersion() {
      return numeroVersion;
  }

  public void setNumeroVersion(String numeroVersion) {
      this.numeroVersion = numeroVersion;
  }

  public String getIdParent() {
      return idParent;
  }

  public void setIdParent(String idParent) {
      this.idParent = idParent;
  }

  public String getCidParent() {
      return cidParent;
  }

  public void setCidParent(String cidParent) {
      this.cidParent = cidParent;
  }

  public String getDateDebutParent() {
      return dateDebutParent;
  }

  public void setDateDebutParent(String dateDebutParent) {
      this.dateDebutParent = dateDebutParent;
  }

  public String getDateFinParent() {
      return dateFinParent;
  }

  public void setDateFinParent(String dateFinParent) {
      this.dateFinParent = dateFinParent;
  }

  public String getDateMiseAJour() {
      return dateMiseAJour;
  }

  public void setDateMiseAJour(String dateMiseAJour) {
      this.dateMiseAJour = dateMiseAJour;
  }

}
