package fr.gouv.lf.commons.impl.model.chrono;

import fr.gouv.lf.commons.core.enums.ModificationType;

public class Modification {

  private ModificationType type;
  private Modificateur modificateur;

  public ModificationType getType() {
      return type;
  }
  public void setType(ModificationType type) {
      this.type = type;
  }
  public Modificateur getModificateur() {
      return modificateur;
  }
  public void setModificateur(Modificateur modificateur) {
      this.modificateur = modificateur;
  }

}
