package fr.gouv.lf.www.list.dto.da;

import fr.gouv.lf.www.list.dto.ListResultDTO;

public class ListDocumentAdministratifDTO extends ListResultDTO {

  private String titre;
  private String sousTitre;

  public String getTitre() {
      return titre;
  }
  public void setTitre(String titre) {
      this.titre = titre;
  }
  public String getSousTitre() {
      return sousTitre;
  }
  public void setSousTitre(String sousTitre) {
      this.sousTitre = sousTitre;
  }



}
