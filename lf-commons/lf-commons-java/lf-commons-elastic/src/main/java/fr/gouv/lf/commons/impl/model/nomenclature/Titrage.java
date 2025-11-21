package fr.gouv.lf.commons.impl.model.nomenclature;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant l'arbo d'un titrage")
public class Titrage {

  @Schema(example="",description="Identifiant")
  private String id;

  public Titrage() {
      super();
  }

  public Titrage(String id) {
      this.id = id;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }
}
