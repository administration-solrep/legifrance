package fr.gouv.lf.www.consult.dl.dto;

import java.io.Serializable;
import java.util.List;

import com.google.common.collect.Lists;

public class DossierLegislatifNiveauDTO implements Serializable {

  private static final long serialVersionUID = 7731534089622544490L;

  private String id;

  private String libelle;

  private List<DossierLegislatifLienDTO> liens = Lists.newArrayList();

  private List<DossierLegislatifNiveauDTO> niveaux = Lists.newArrayList();

  public DossierLegislatifNiveauDTO() {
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

  public List<DossierLegislatifLienDTO> getLiens() {
      return liens;
  }

  public void setLiens(List<DossierLegislatifLienDTO> liens) {
      this.liens = liens;
  }

  public List<DossierLegislatifNiveauDTO> getNiveaux() {
      return niveaux;
  }

  public void setNiveaux(List<DossierLegislatifNiveauDTO> niveaux) {
      this.niveaux = niveaux;
  }

}
