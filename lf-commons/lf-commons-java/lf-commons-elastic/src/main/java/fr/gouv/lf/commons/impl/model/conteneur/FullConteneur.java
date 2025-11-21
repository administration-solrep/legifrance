package fr.gouv.lf.commons.impl.model.conteneur;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un conteneur")
public class FullConteneur extends Conteneur {

  @Schema(description="Structure du conteneur")
  private StructureTxt structure = new StructureTxt();

  public StructureTxt getStructure() {
      return structure;
  }

  public void setStructure(StructureTxt structure) {
      this.structure = structure;
  }

}
