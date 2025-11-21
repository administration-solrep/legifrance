package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.Opposabilite;

public enum CircFacet implements EnumFacet {

  DOMAINE("domaines", "domaine"),
  DATE_SIGNATURE("dateSignature", "dateSignature"),
  DATE_MEL("dateExport", "dateMEL"),
  MIN_DEPOSANT("utilisateurDeposantMinistere", "minDeposant"),
  MIN_CONCERNE("ministeresDeposants", "minConcerne"),
  MOTS_CLEFS("motsCles", "motCle"),
  DATE_MEA("dateMiseApplication", "dateMEA"),
  REF_PUBLI("referencePublicationJoBo", "refPubli"),
  RESUME("resume", "resume"),
  TEXTE_REF("textesReferences.textesReferences", "texteRef"),
  NUMERO_INTERNE("numeroInterne", "numInterne"),
  NOR("nor", "nor"),
  OPPOSABILITE("opposable", "opposabilite");

  private final String field;
  private final String name;

  private CircFacet(String field, String name) {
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

      EnumWithValue usedEnum;

      switch (this) {
        case OPPOSABILITE:
            usedEnum = Opposabilite.valueOfIgnoreCase(field);
            break;
        default:
            usedEnum = null;
            break;
        }
      return usedEnum;
  }

  public static CircFacet getFacetFromField(String field) {
      CircFacet facetFromField = null;
      for (CircFacet facet : CircFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }

      return facetFromField;
  }

  public static CircFacet getFacetFromName(String name) {
      CircFacet facetFromName = null;
      for (CircFacet facet : CircFacet.values()) {
        if (facet.getName().equals(name)) {
            facetFromName = facet;
        }
      }

      return facetFromName;
  }

}
