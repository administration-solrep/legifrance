package fr.gouv.lf.commons.impl.model.texte;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant une décision attaquée")
public class DecisionAttaquee {

  @Schema(example="",description="formation")
  private String formation;

  @Schema(example="32472144000000",description="Date de la décision")
  private Date date;

  public String getFormation() {
      return formation;
  }

  public void setFormation(String formation) {
      this.formation = formation;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

}
