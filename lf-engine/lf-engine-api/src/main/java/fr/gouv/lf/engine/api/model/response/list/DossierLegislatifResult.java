package fr.gouv.lf.engine.api.model.response.list;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant le résultat d'un dossier législatif")
public class DossierLegislatifResult {

  private static final String DATES_TIMEZONE = "UTC";
  private static final String DAY_DATE_PATTERN = "yyyy-MM-dd";

  @Schema(description="Identifiant", example="JORFDOLE000037460423")
  private String id;

  @Schema(description="Titre",
                    example="LOI n° 2019-30 du 20 janvier 2019 habilitant le Gouvernement à prendre par ordonnance les mesures de préparation au retrait du Royaume-Uni de l'Union européenne")
  private String titre;

  @Schema(description="Type", example="LOI_PUBLIEE")
  private String type;

  @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = DAY_DATE_PATTERN,
        timezone = DATES_TIMEZONE)
  @Schema(description="Date de création", example="2019-01-21")
  private Date dateCreation;

  @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = DAY_DATE_PATTERN,
        timezone = DATES_TIMEZONE)
  @Schema(description="Date de dernière modification", example="2019-01-21")
  private Date dateDerniereModification;

  @Schema(description="Liste des dossiers")
  private List<DossierResult> dossiers = new ArrayList<>();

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

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public Date getDateCreation() {
      return dateCreation;
  }

  public void setDateCreation(Date dateCreation) {
      this.dateCreation = dateCreation;
  }

  public Date getDateDerniereModification() {
      return dateDerniereModification;
  }

  public void setDateDerniereModification(Date dateDerniereModification) {
      this.dateDerniereModification = dateDerniereModification;
  }

  public List<DossierResult> getDossiers() {
      return dossiers;
  }

}
