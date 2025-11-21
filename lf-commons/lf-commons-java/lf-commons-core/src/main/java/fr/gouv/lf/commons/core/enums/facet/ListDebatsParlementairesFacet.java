package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * Enumeration utilisee pour les differents domaines de facettes utilisees pour l'ecran de restitution des debats parlementaires.
 *
 * @author Sopra-Steria.
 */
public enum ListDebatsParlementairesFacet implements EnumFacet{

  /** Date ou periode de publication.*/
  DATE_PUBLICATION("dateParution", "facettedateParution"),
  /** Type de publication (AN, SN, CG...)*/
  TYPE_DE_PUBLICATION("typePublication", "facetteTypePublication"),;

  private String field;
  private String name;

  private ListDebatsParlementairesFacet(String field, String name) {
    this.field = field;
    this.name = name;
  }

  @Override
  public String getField() {
    return this.field;
  }

  @Override
  public String getName() {
    return this.name;
  }

  @Override
  public EnumWithValue getEnumFromData(String field) {
    return null;
  }

}
