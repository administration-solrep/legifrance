package fr.gouv.lf.www.consult.dl.dto;

import java.io.Serializable;

import fr.gouv.lf.www.consult.dl.util.DossierLegislatifDetailType;

public class DossierLegislatifDetailDTO implements Serializable {

  private static final long serialVersionUID = -2824416937544154513L;

  private DossierLegislatifDetailType type;

  private String id;

  private String libelle;

  private String contenu;

  public DossierLegislatifDetailDTO() {
      // nothing to do
  }

  public DossierLegislatifDetailType getType() {
      return type;
  }

  public void setType(DossierLegislatifDetailType type) {
      this.type = type;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getLibelle() {
      return libelle;
  }

  public void setLibelle(String libelle) {
      this.libelle = libelle;
  }

  public String getContenu() {
      return contenu;
  }

  public void setContenu(String contenu) {
      this.contenu = contenu;
  }

}
