package fr.gouv.lf.commons.es.impl.enums;

import fr.gouv.lf.commons.es.config.IIndex;

public enum EsIndexTestEnum implements IIndex {
// @formatter:off
  /**
   * Index stable : pour la recherche
   */
  TEST("data_test")
  ;
  // @formatter:on

  private String name;

  private EsIndexTestEnum(String name) {
      this.name = name;
  }

  @Override
  public String getName() {
      return name;
  }
}
