package spec.dto;

import java.util.List;

public class FiltreDTO {
  private String facette;
  private List<String> valeurs;

  // Constructeurs
  public FiltreDTO() {
  }

  public FiltreDTO(String facette, List<String> valeurs) {
    this.facette = facette;
    this.valeurs = valeurs;
  }

  // Getters et Setters
  public String getFacette() {
    return facette;
  }

  public void setFacette(String facette) {
    this.facette = facette;
  }

  public List<String> getValeurs() {
    return valeurs;
  }

  public void setValeurs(List<String> valeurs) {
    this.valeurs = valeurs;
  }
}
