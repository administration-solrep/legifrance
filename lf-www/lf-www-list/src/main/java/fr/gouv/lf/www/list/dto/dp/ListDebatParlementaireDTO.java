package fr.gouv.lf.www.list.dto.dp;

import fr.gouv.lf.www.list.dto.ListResultDTO;

public class ListDebatParlementaireDTO extends ListResultDTO {

  private String titre;
  private String typePublication;
  private String pathToFile;

  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }

  public String getTypePublication() {
    return typePublication;
  }

  public void setTypePublication(String typePublication) {
    this.typePublication = typePublication;
  }

  public String getPathToFile() {
    return pathToFile;
  }

  public void setPathToFile(String pathToFile) {
    this.pathToFile = pathToFile;
  }

}
