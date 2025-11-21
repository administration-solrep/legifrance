package fr.gouv.lf.commons.impl.model.dl;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant une législature")
public class Legislature {

  @Schema(example="14",description="Identifiant")
  private String id;

  @Schema(example="XIVème législature",description="libellé")
  private String libelle;

  @Schema(example="1340668800000",description="Date de début")
  private Date dateDebut;

  @Schema(example="1498435200000",description="Date de fin")
  private Date dateFin;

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

}
