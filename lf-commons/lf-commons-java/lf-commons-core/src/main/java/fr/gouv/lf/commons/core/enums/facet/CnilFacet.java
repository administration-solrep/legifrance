package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * Enumeration de facettes pour le fonds CNIL.
 *
 * @author Sopra-Steria.
 */
public enum CnilFacet implements EnumFacet {

  DATE_DELIB("dateTexte", "timeInterval"),
  TYPE("nature", "facetteNature"),
  NATURE_DELIB("natureDelib", "facetteNatureDelib"),
  NOR("nor", "nor"),
  NUMERO_DELIB("num", "numeroDelib");

  private String field;
  private String name;

  private CnilFacet(String field, String name) {
    this.field = field;
    this.name = name;
  }

  public String getField() {
    return field;
  }

  public String getName() {
    return name;
  }

  @Override
  public EnumWithValue getEnumFromData(String field) {

    return null;
  }

  /**
   * Methode permettant de recuperer une facette a partir de son nom.
   *
   * @param name Nom de la facette cible.
   * @return L'objet {@code CnilFacet} correspondant.
   */
  public static CnilFacet getFacetFromName(String name) {
    CnilFacet facetFromName = null;
    for (CnilFacet facet : CnilFacet.values()) {
      if (facet.getName().equals(name)) {
        facetFromName = facet;
      }
    }
    return facetFromName;
  }

  /**
   * Methode permettant de recuperer une facette a partir de son champ.
   *
   * @param field Champ de la facette cible.
   * @return L'objet {@code CnilFacet} correspondant.
   */
  public static CnilFacet getFacetFromField(String field) {
    CnilFacet facetFromField = null;
    for (CnilFacet facet : CnilFacet.values()) {
      if (facet.getField().equals(field)) {
        facetFromField = facet;
      }
    }
    return facetFromField;
  }

}
