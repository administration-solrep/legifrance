package fr.gouv.lf.www.shared.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.Test;


public class FacetCodeDTOTest {
  @Test
  public void testSortList() {
    Map<Object, DetailFacetteDTO>  sortedFacetteCode = buildFacetCode().getSortedValues();
    assertTrue("La liste générée est nulle.", !sortedFacetteCode.isEmpty());
    List<DetailFacetteDTO> sortedList = sortedFacetteCode.values().stream()
    .collect(Collectors.toList());

    assertValue(sortedList.get(0).getLabel(), "Code de l'artisanat");
    assertValue(sortedList.get(1).getLabel(), "Code de l'aviation civile");
    assertValue(sortedList.get(2).getLabel(), "Code civil");
    assertValue(sortedList.get(3).getLabel(), "Code de déontologie des architectes");
    assertValue(sortedList.get(4).getLabel(), "Code des douanes");
    assertValue(sortedList.get(5).getLabel(), "Code de l'éducation nationale");
    assertValue(sortedList.get(6).getLabel(), "Code de la légion d’honneur");
    assertValue(sortedList.get(7).getLabel(), "Livre des procédures pénales");
    assertValue(sortedList.get(8).getLabel(), "Code du service national");
    assertValue(sortedList.get(9).getLabel(), "Code de la voirie routière");

  }

  private void assertValue(String inputFromList, String expectedValue) {
    assertEquals(
        "La valeur attendue [" + expectedValue + "] ne correspond pas à ce qui fourni [" + inputFromList + "]",
        inputFromList, expectedValue);
  }

  private FacetCodeDTO buildFacetCode() {
    FacetCodeDTO facetteCode = new FacetCodeDTO();
    Map<Object, DetailFacetteDTO> values = new LinkedHashMap<>();

    DetailFacetteDTO element0 = new DetailFacetteDTO();
    element0.setLabel("Code civil");
    values.put(0,element0);

    DetailFacetteDTO element1 = new DetailFacetteDTO();
    element1.setLabel("Code du service national");
    values.put(1,element1);

    DetailFacetteDTO element2 = new DetailFacetteDTO();
    element2.setLabel("Code des douanes");
    values.put(2,element2);

    DetailFacetteDTO element3 = new DetailFacetteDTO();
    element3.setLabel("Code de l'artisanat");
    values.put(3,element3);

    DetailFacetteDTO element4 = new DetailFacetteDTO();
    element4.setLabel("Code de l'éducation nationale");
    values.put(4,element4);

    DetailFacetteDTO element5 = new DetailFacetteDTO();
    element5.setLabel("Code de déontologie des architectes");
    values.put(5,element5);

    DetailFacetteDTO element6 = new DetailFacetteDTO();
    element6.setLabel("Livre des procédures pénales");
    values.put(6,element6);

    DetailFacetteDTO element7 = new DetailFacetteDTO();
    element7.setLabel("Code de la voirie routière");
    values.put(7,element7);

    DetailFacetteDTO element8 = new DetailFacetteDTO();
    element8.setLabel("Code de l'aviation civile");
    values.put(8,element8);

    DetailFacetteDTO element9 = new DetailFacetteDTO();
    element9.setLabel("Code de la légion d’honneur");
    values.put(9,element9);

    facetteCode.setValues(values);
    return facetteCode;
  }
}
