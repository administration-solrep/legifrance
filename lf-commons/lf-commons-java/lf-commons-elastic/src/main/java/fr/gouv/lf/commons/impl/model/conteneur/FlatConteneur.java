package fr.gouv.lf.commons.impl.model.conteneur;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;

public class FlatConteneur extends Conteneur implements IIdentifiable {

  private List<FlatTexte> textes = new ArrayList<>();

  public List<FlatTexte> getTextes() {
      return textes;
  }

  public void setTextes(List<FlatTexte> textes) {
      this.textes = textes;
  }

}
