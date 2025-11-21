package fr.gouv.lf.commons.impl.model.index;

import fr.gouv.lf.commons.es.intf.IIdentifiable;

public class Desindexation implements IIdentifiable {

  private String id;

  @Override
  public String getId() {

      return id;
  }

  @Override
  public void setId(String id) {
      this.id = id;

  }

}
