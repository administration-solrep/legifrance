package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * Enumeration utilisee pour les differents domaines de facettes utilises pour
 * les ecrans de restitution des BOCC.
 *
 * @author Sopra-Steria.
 */
public enum ListBoccFacet implements EnumFacet{
  /** Date ou periode de publication.*/
  INTERVAL_PUBLICATION("intervalPublication", "facetteIntervalPublication"),
  /** Emetteur du BOCC (TRA ou AGR).*/
  DEPARTMENT("department", "facetteDepartment"),
  /** IDCC.*/
  IDCC("idcc", "facetteIdcc");

  private String field;
  private String name;

  private ListBoccFacet(String field, String name) {
    this.field = field;
    this.name =  name;
  }

  @Override
  public EnumWithValue getEnumFromData(String field) {
    return null;
  }

  public String getField() {
    return field;
  }

  public String getName() {
    return name;
  }

}
