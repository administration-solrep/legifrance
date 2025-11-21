package fr.gouv.lf.commons.core.enums.facet;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;

/**
 * Enumeration pour le fonds "Jurisprudence financiere".
 *
 * @author Sopra-Steria.
 */
public enum JufiFacet implements EnumFacet {

  JURIDICTION_NATURE("natureJuridiction", "juridiction"),
  PUBLICATION_RECUEIL("publicationRecueil", "publiRecueil"),
  DATE_DECISION("dateTexte", "dateDecision"),
  DATE_VERSEMENT("dateVersement", "dateVersement"),
  NUMERO_DECISION("num.search", "numDecision");

  private final String field;
  private final String name;

  private JufiFacet(String field, String name) {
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
    EnumWithValue usedEnum = null;
    if (StringUtils.isNotEmpty(field)) {
      if (JURIDICTION_NATURE.name().equals(field)) {
        usedEnum = Juridictions.valueOf(field);
      } else if (PUBLICATION_RECUEIL.name().equals(field)) {
        usedEnum = PublicationRecueil.valueOf(field);
      }
    }
    return usedEnum;
  }

  /**
   * Methode permettant de recuperer une enumeration a partir de son libelle.
   *
   * @param field Libelle de l'enumeration a recuperer.
   * @return Enumeration de type {@code JufiFacet} correspondant au libelle fourni.
   */
  public static JufiFacet getFacetFromField(String field) {
    JufiFacet facetFromField = null;
        for (JufiFacet facet : JufiFacet.values()) {
          if (facet.getField().equals(field)) {
              facetFromField = facet;
          }
        }
        return facetFromField;
    }

}
