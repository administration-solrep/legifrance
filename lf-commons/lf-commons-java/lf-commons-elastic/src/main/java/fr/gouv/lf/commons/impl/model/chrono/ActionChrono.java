package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.enums.ModificationType;

public class ActionChrono {

  private ModificationType action;
  private List<ParentChrono> parents = new ArrayList<>();

  public ModificationType getAction() {
      return action;
  }

  public void setAction(ModificationType action) {
      this.action = action;
  }

  public List<ParentChrono> getParents() {
      return parents;
  }

}
