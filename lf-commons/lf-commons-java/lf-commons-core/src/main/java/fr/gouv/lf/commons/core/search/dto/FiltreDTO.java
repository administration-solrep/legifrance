package fr.gouv.lf.commons.core.search.dto;

import fr.gouv.lf.commons.core.DatePeriod;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Schema(description = "Objet décrivant un filtre de recherche")
public class FiltreDTO implements Serializable {

  private static final long serialVersionUID = -5919732615721036989L;

  @Schema(description="Nom de la facette => nom du filtre", example="JURIDICTION_NATURE")
  private String facette;

  @Schema(description="Liste des valeurs du filtre dans le cas d'un filtre textuel ou d'un filtre via option textuelle",
                    example="[\"TRIBUNAL_ADMINISTATIF\",\"COURS_APPEL\"]")
  private List<String> valeurs;

  @Schema(description="Map des sous-valeur d'une valeur de filtre dans le cas d'un filtre par option texte. "
        + "La clé doit être la valeur correspondante au parent dans la liste 'valeurs'",
                    example="{\"TRIBUNAL_ADMINISTATIF\" : [\"Bordeaux\", \"Lille\"]}")
  private Map<String, List<String>> multiValeurs;

  @Schema(description="Période de dates dans le cas d'un filtre par période")
  private DatePeriod dates;

  @Schema(description="Date unique dans le cas d'un filtre par date",example="2016-01-01")
  private Date singleDate;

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

  public DatePeriod getDates() {
      return dates;
  }

  public void setDates(DatePeriod dates) {
      this.dates = dates;
  }

  public Map<String, List<String>> getMultiValeurs() {
      return multiValeurs;
  }

  public void setMultiValeurs(Map<String, List<String>> multiValeurs) {
      this.multiValeurs = multiValeurs;
  }

  public Date getSingleDate() {
      return singleDate;
  }

  public void setSingleDate(Date singleDate) {
      this.singleDate = singleDate;
  }

}
