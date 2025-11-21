package fr.gouv.lf.www.consult.dl.dto;

import java.io.Serializable;

public class DossierLegislatifLienDTO implements Serializable {

  private static final long serialVersionUID = 3767261752790490880L;

  private String id;

  private String libelle;

  private String url;

  private String contenu;

  public DossierLegislatifLienDTO() {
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

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public String getContenu() {
      return contenu;
  }

  public void setContenu(String contenu) {
      this.contenu = contenu;
  }

}
