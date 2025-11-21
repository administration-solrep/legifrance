package fr.gouv.lf.www.consult.dl.dto;

import java.io.Serializable;

public class DossierLegislatifDossierDTO implements Serializable {

  private static final long serialVersionUID = -2424894512107328040L;

  private String id;

  private String libelle;

  private String contenu;

  public DossierLegislatifDossierDTO() {
      // nothing to do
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
