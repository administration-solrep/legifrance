package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

/**
 * Enumeration indiquant le type de parlement choisi pour les questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
public enum TypeParlement implements EnumWithValue {
  AN("Assemblée Nationale"),
  SN("Sénat");

  /** Libelle du champs de l'enumeration.*/
  private String name;

  private TypeParlement(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }

  @Override
  public String getValue() {
    return null;
  }

  @Override
  public List<String> getAllValues() {
    return new ArrayList<>();
  }

  public static List<TypeParlement> getAllFields() {
    return Arrays.asList(TypeParlement.values());
  }

}
