package fr.gouv.lf.search.builder.cetat;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonpUtils;
import co.elastic.clients.json.SimpleJsonpMapper;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.cetat.CetatConfiguration;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 *
 * @author sopra-steria
 *
 * classe de test pour le builder CetatFilter
 *
 */
public class CetatFilterBuilderTest {


  @Test
  public void buildESFilterRequest_should_return_QueryBuilder_with_termquery_Cour_de_discipline_budgetaire_et_financiere() {
    //given
    String result = "{\"bool\":{\"minimum_should_match\":\"1\",\"should\":[{\"bool\":{\"must\":[{\"term\":{\"natureJuridiction\":{\"value\":\"COURS_DE_DISCIPLINE\"}}}]}}]}}";

    FondConfiguration fondConfiguration = new CetatConfiguration();
    CetatFilterBuilder cetatFilterBuilder = new CetatFilterBuilder(fondConfiguration);
    FiltreDTO filtreDTO = new FiltreDTO();
    filtreDTO.setFacette("JURIDICTION_NATURE");

    filtreDTO.setMultiValeurs(Map.of("COURS_DE_DISCIPLINE",List.of()));
    cetatFilterBuilder.withFilter(filtreDTO);

    //when
    Query queryBuilder = cetatFilterBuilder.buildESFilterRequest();
    assertNotNull(queryBuilder);
    assertEquals(result, JsonpUtils.toJsonString(queryBuilder, SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS));

  }
}
