package fr.gouv.lf.commons.core;

public interface EnumFacet {

  public String getField();

  public String getName();

  public EnumWithValue getEnumFromData(String field);

}
