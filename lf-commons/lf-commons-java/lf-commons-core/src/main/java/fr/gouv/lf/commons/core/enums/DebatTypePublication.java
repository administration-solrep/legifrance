package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * Enumeration pour les differents types de publications liees aux debats parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
public enum DebatTypePublication implements EnumWithValue {
  AN("Compte rendu des débats de l’Assemblée nationale : compte rendu intégral des séances"),
  AN_BIS("Compte rendu des débats de l’Assemblée nationale : articles, amendements, annexes"),
  SN("Compte rendu des débats du Sénat"),
  CG("Compte rendu des débats du Congrès");

  private String typePublication;

  private DebatTypePublication(String typePublication) {
    this.typePublication = typePublication;
  }

  @Override
  public String getValue() {
    return null;
  }

  @Override
  public List<String> getAllValues() {
    List<String> allTypesPublications = new ArrayList<>();
    for (DebatTypePublication dtp : DebatTypePublication.values()) {
      allTypesPublications.add(dtp.getTypePublication());
    }
    return allTypesPublications;
  }

  public String getTypePublication() {
    return typePublication;
  }



}
