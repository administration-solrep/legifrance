package fr.gouv.lf.www.list.dto.dl;

import java.io.Serializable;

public class ListDossierDTO implements Serializable {

  private static final long serialVersionUID = 966140337858144752L;

  private String idTexte;

  private String libelleTexte;

  public ListDossierDTO() {
      // nothing to do
  }

  public String getIdTexte() {
      return idTexte;
  }

  public void setIdTexte(String idTexte) {
      this.idTexte = idTexte;
  }

  public String getLibelleTexte() {
      return libelleTexte;
  }

  public void setLibelleTexte(String libelleTexte) {
      this.libelleTexte = libelleTexte;
  }

}
