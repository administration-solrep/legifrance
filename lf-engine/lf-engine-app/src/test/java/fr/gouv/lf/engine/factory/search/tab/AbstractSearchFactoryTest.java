package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.json.JsonData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Classe abstraite contenant du code utilise pour les classes de tests de factories
 * de recherche.
 *
 * @author Sopra-Steria.
 */
public abstract class AbstractSearchFactoryTest {

  /**
   *
   * @param values
   * @return
   */
  public JsonData buildDocumentField(Object... values) {
    List<Object> list = new ArrayList<>(Arrays.asList(values));
    return JsonData.of(list);
  }
}
