package fr.gouv.lf.www.list.dto.dl;

import java.io.Serializable;
import java.util.List;

import com.google.common.collect.Lists;

public class ListDossierLegislatifDTO implements Serializable {

  private static final long serialVersionUID = -1333222533482741766L;

  private String id;

  private String titre;

  private List<ListDossierDTO> dossiers = Lists.newArrayList();

  public ListDossierLegislatifDTO() {
      // nothing to do
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public List<ListDossierDTO> getDossiers() {
      return dossiers;
  }

  public void setDossiers(List<ListDossierDTO> dossiers) {
      this.dossiers = dossiers;
  }

}
