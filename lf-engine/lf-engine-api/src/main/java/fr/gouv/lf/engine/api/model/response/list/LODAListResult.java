package fr.gouv.lf.engine.api.model.response.list;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant un résultat LODA")
public class LODAListResult {

  @Schema(example="LEGITEXT000033280430",description="Identifiant unique")
  private String id;

  @Schema(example="JORFTEXT000033279563",description="Chronical ID")
  private String cid;

  @Schema(example="VIGUEUR",description="Etat juridique")
  private String etat;

  @JsonProperty("titreLong")
  @Schema(example="Ordonnance n° 2016-1406 du 20 octobre 2016 portant adaptation et simplification de la législation relative à l'Etablissement français du sang et aux activités liées à la transfusion sanguine",
    description="Titre")
  private String titre;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de début")
  private Date dateDebut;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de fin")
  private Date dateFin;

  @JsonProperty("dateDerniereModif")
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de dernière mise à jour")
  private Date lastUpdate;

  @Schema(description="Liste des dossiers législatifs")
  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  public Date getLastUpdate() {
      return lastUpdate;
  }

  public void setLastUpdate(Date lastUpdate) {
      this.lastUpdate = lastUpdate;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public void setDossiersLegislatifs(List<DossierLegislatif> dossiersLegislatifs) {
      this.dossiersLegislatifs = dossiersLegislatifs;
      Collections.sort(this.dossiersLegislatifs);
  }
}
