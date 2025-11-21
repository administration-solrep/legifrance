package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link JufiSearchFactory}
 *
 * @author Sopra-Steria.
 */
public class JufiSearchFactoryTest extends AbstractSearchFactoryTest {

  @Test
  public void testTransformResult() {
    SearchResult searchResult = JufiSearchFactory.getInstance().transformResult(buildJufiSearchHit());
    assertNotNull("Le searchResult est nul.", searchResult);
    assertEquals("L'id de searchResult est incorrect.", "JUFITEXT000028266193", searchResult.getTitles().getFirst().getId());
    assertTrue("Le titre de searchResult est incorrect.", StringUtils.isNotEmpty(searchResult.getTitles().getFirst().getTitle()));
  }

  private Hit<?> buildJufiSearchHit() {
    Map<String, JsonData> map = new HashMap<>();
    JsonData dfTitre = JsonData.of("Cour des comptes. 4ème chambre. Arrêt d'appel. 06/05/2010. Gestion de fait " +
      "des deniers de la commune de Noisy-le-Grand (Seine-Saint-Denis) - Ligne de compte - Association Michel Simon Arts Production" +
      " - Appel d'un jugement de la chambre régionale des comptes (CRC) d'Ile-de-France. n° 57805.");
    map.put("titre", dfTitre);
    JsonData dfId = JsonData.of("JUFITEXT000028266193");
    map.put("id", dfId);
    return Hit.of(hb -> hb.index("data_circulaire").id("-1").fields(map));
  }

}
