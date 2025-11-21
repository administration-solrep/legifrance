package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 *
 * @author legifrance
 *
 */
public class CircSearchFactoryTest extends AbstractSearchFactoryTest {

  @Test
  public void transformResultTest() {
    SearchResult searchResult = CircSearchFactory.getInstance().transformResult(buildSearchHit());
    assertNotNull("Le searchResult est nul.", searchResult);
    assertEquals("Le nor de searchResult est incorrect","CPAE1832693J",searchResult.getNor());
    assertEquals("La datePUblication de searchResult est incorrect","Thu Nov 29 01:00:00 CET 2018",searchResult.getDatePublication().toString());
    assertEquals("La sizeAttachment de searchResult est incorrect","101,5 Ko",searchResult.getSizeAttachment());
    assertEquals("Le cid de searchResult est incorrect","44127",searchResult.getTitles().getFirst().getCid());
    assertEquals("L'id de searchResult est incorrect", "44127",searchResult.getTitles().getFirst().getId());
    assertEquals("Le Nor de searchResult est incorrect","Convention de délégation de gestion administrative",searchResult.getTitles().getFirst().getTitle());
    assertEquals("La startDate de searchResult est incorrect","Sat Nov 24 01:00:00 CET 2018",searchResult.getTitles().getFirst().getStartDate().toString());
    assertEquals("L'origin de searchResult est incorrect","CIRC",searchResult.getOrigin());
    assertEquals("L'idAttachement de searchResult est incorrect","Convention de délégation",searchResult.getIdAttachment());
    List<Object> list = new ArrayList<>();
    list.add("Ecologie");
    assertEquals("Le motsCles de searchResult est incorrect",list,searchResult.getMotsCles());

  }

  private Hit<?> buildSearchHit() {
    Map<String, JsonData> m = new HashMap<>();

    JsonData dfNor = JsonData.of("cpae1832693j");
    m.put("nor", dfNor);

    JsonData dfDateDepot = JsonData.of("2018-11-29T00:00:00.000Z");
    m.put("dateDepot", dfDateDepot);

    JsonData dfSize = JsonData.of("101,5 Ko");
    m.put("sizeToDisplay", dfSize);

    JsonData dfMotsCles = JsonData.of("Ecologie");
    m.put("motsCles", dfMotsCles);

    JsonData dfTitre = JsonData.of("Convention de délégation de gestion administrative");
    m.put("titre", dfTitre);

    JsonData dfAttachContent = JsonData.of("LA DIRECTION REGIONALE DES FINANCES PUBLIQUES D’ILE-DE-FRANCE ET DE PARIS (DRFIP PARIS)");
    m.put("attachment.content", dfAttachContent);

    JsonData dfId = JsonData.of("44127");
    m.put("id", dfId);

    JsonData dfDateSignature = JsonData.of("2018-11-24T00:00:00.000Z");
    m.put("dateSignature", dfDateSignature);

    JsonData dfAttachmentName = JsonData.of("Convention de délégation");
    m.put("attachment.name", dfAttachmentName);

    return Hit.of (b -> b.index("data_circulaire").id("-1").fields(m));
  }


}
