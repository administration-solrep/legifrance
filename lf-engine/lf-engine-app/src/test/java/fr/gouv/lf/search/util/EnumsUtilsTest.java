package fr.gouv.lf.search.util;

import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Classe de tests pour l'utilitaire {@link EnumsUtils}.
 *
 * @author Sopra-Steria.
 */
class EnumsUtilsTest {

  @Test
  void getValueFromKey_Should_return_value() {
    String key = Juridictions.COURS_DE_DISCIPLINE.name();
    String value = "Cour de discipline budgétaire et financière";
    String result = EnumsUtils.getValueFromKey(key);
    assertEquals(value, result);
  }

  @Test
  void getValueFromKey_Should_return_null() {
    String key = "test_key";
    String result = EnumsUtils.getValueFromKey(key);
    assertNull(result);
  }

  @Test
  void convertOperateurOperateurEt() {
    Operator result = EnumsUtils.convertOperator(Operateur.ET);
    assertEquals(Operator.And ,result);
  }


  @Test
  void convertOperateurOperateurOu() {
    Operator result = EnumsUtils.convertOperator(Operateur.OU);
    assertEquals(Operator.Or ,result);
  }
}
