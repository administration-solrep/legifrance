package fr.gouv.lf.search.util;

import fr.gouv.lf.commons.core.search.enums.Operateur;
import org.apache.commons.lang3.StringUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import fr.gouv.lf.commons.core.enums.Juridictions;

/**
 * @author Sopra-Steria.
 */
public class EnumsUtils {

  /**
   * méthode utilitaire permettant de retourner la value d'une Juridictions en passant la key en
   * paramètre.
   *
   * @param key
   * @return value de l'enum
   */
  public static String getValueFromKey(String key) {
    if (StringUtils.isNotEmpty(key)) {
      for (Juridictions juridiction : Juridictions.values()) {
        if (key.equals(juridiction.name())) {
          return juridiction.getValue();
        }
      }
    }
    return null;
  }

  public static Operator convertOperator(Operateur operateur) {
    if (Operateur.ET.equals(operateur)) {
      return Operator.And;
    } else if (Operateur.OU.equals(operateur)) {
      return Operator.Or;
    }

    return null;
  }
}
