package fr.gouv.lf.search.builder.defaut;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.cetat.CetatConfiguration;
import fr.gouv.lf.search.fond.code.CodeAllFondConfiguration;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DefaultFilterBuilderTest {

  @Test
  public void buildStandardFilters_should_return_set_QueryBuilder_with_filter_boolmustnot_when_fondconfiguration_is_CodeAllFondConfiguration(){
    //given
    String expectedResult = "[Query: {\"bool\":{\"must_not\":[{\"terms\":{\"etat\":[\"ABROGE\"],\"boost\":1.0}}]}}, Query: {\"terms\":{\"nature\":[\"CODE\"],\"boost\":1.0}}, Query: {\"terms\":{\"origine\":[\"LEGI\"],\"boost\":1.0}}]";
    FondConfiguration codeAllFondConfiguration = new CodeAllFondConfiguration();
    DefaultFilterBuilder defaultFilterBuilder = new DefaultFilterBuilder(codeAllFondConfiguration);

    //when

    Set<Query> buildStandardFilters = defaultFilterBuilder.buildStandardFilters();
    assertNotNull(buildStandardFilters);

    //transform the result set to have sorted list so everytime we run the test the same order so we can compare queries.
    List<String> buildStandardFiltersSorted = buildStandardFilters.stream().
      map(Query::toString)
      .sorted()
      .toList();

    //then
    assertNotNull(buildStandardFiltersSorted);
    assertEquals(expectedResult, buildStandardFiltersSorted.toString());

  }


  @Test
  public void buildStandardFilters_should_return_set_QueryBuilder_without_filter_boolmustnot_when_fondconfiguration_is_not_CodeAllFondConfiguration(){
    //given
    String expectedResult = "[Query: {\"terms\":{\"origine\":[\"CETAT\"],\"boost\":1.0}}]";
    FondConfiguration cEtatConfiguration = new CetatConfiguration();
    DefaultFilterBuilder defaultFilterBuilder = new DefaultFilterBuilder(cEtatConfiguration);

    //when

    Set<Query> buildStandardFilters = defaultFilterBuilder.buildStandardFilters();
    assertNotNull(buildStandardFilters);

    //transform the result set to have sorted list so everytime we run the test the same order so we can compare queries.
    List<String> buildStandardFiltersSorted = buildStandardFilters.stream().
      map(Query::toString)
      .sorted()
      .toList();

    //then
    assertNotNull(buildStandardFiltersSorted);
    assertEquals(expectedResult, buildStandardFiltersSorted.toString());

  }


}
