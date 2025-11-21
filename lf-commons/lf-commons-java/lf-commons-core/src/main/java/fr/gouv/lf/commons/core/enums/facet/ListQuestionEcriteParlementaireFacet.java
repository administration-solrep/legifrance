package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * Enumeration utilisee pour les differents domaines de facettes utilisees pour l'ecran de restitution des questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
public enum ListQuestionEcriteParlementaireFacet implements EnumFacet{

  /** Date ou periode de publication. */
  DATE_PUBLICATION("periodePublication", "facettePeriodePublication"),
  /** Type de parlement (Assemblee, Senat...)*/
  TYPE_PARLEMENT("typeParlement", "facetteTypeParlement");

  private String field;
  private String name;

  private ListQuestionEcriteParlementaireFacet(String field, String name) {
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
