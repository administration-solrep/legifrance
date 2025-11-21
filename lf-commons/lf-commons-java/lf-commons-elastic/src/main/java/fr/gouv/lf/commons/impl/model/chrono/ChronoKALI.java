package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;

public class ChronoKALI implements IIdentifiable {

  private String id;
  private String cidTexte;
  private List<Regroupement> chronoKALI = new ArrayList<>(); // NOSONAR

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getCidTexte() {
      return cidTexte;
  }

  public void setCidTexte(String cidTexte) {
      this.cidTexte = cidTexte;
  }

  public List<Regroupement> getChronoKALI() {
      return chronoKALI;
  }

}
