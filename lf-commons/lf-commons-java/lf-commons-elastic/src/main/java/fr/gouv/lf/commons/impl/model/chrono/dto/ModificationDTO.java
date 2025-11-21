package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.ModificationType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant une modification")
public class ModificationDTO {

  @Schema(example="TRANSFERT",description="Type de modification")
  private ModificationType type;

  @Schema(description="Elément ayant apporté la modification")
  private ModificateurDTO modificateur;

  public ModificationType getType() {
      return type;
  }
  public void setType(ModificationType type) {
      this.type = type;
  }
  public ModificateurDTO getModificateur() {
      return modificateur;
  }
  public void setModificateur(ModificateurDTO modificateur) {
      this.modificateur = modificateur;
  }

}
