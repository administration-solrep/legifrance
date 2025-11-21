package fr.gouv.lf.commons.core.enums.facet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;

public enum AccoFacet implements EnumFacet {

  THEME("themes.libelle", "theme"),
  SIGNATAIRE("syndicats.libelle", "syndicat"),
  SIRET_RAISON_SOCIALE("siret/raisonSociale.search", "siret"),
  DATE_SIGNATURE("dateTexte", "dateSignature"),
  DATE_DIFFUSION("dateDiffusion", "dateDiffusion"),
  ACTIVITE_PRINCIPALE("secteur.search", "activite"),
  CODE_APE("codeApe", "codeApe"),
  IDCC("codeIdcc", "idcc"),
  VILLE("adressesPostales.ville.search", "ville"),
  CODE_POSTAL("adressesPostales.codePostal", "codePostal");

  private final String field;
  private final String name;

  private AccoFacet(String field, String name) {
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

  public static AccoFacet getFacetFromField(String field) {
      AccoFacet facetFromField = null;
      for (AccoFacet facet : AccoFacet.values()) {
        if (facet.getField().equals(field)) {
            facetFromField = facet;
        }
      }

      return facetFromField;
  }

  public static AccoFacet getFacetFromName(String name) {
      AccoFacet facetFromName = null;
      for (AccoFacet facet : AccoFacet.values()) {
        if (facet.getName().equals(name)) {
            facetFromName = facet;
        }
      }

      return facetFromName;
  }

}
