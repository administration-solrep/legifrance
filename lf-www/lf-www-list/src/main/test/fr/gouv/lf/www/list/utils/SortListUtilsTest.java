package fr.gouv.lf.www.list.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import fr.gouv.lf.www.list.dto.ListResultDTO;

/**
 * Classe de tests utilisee par {@link SortListUtils}.
 * @author Sopra-Steria.
 *
 */
public class SortListUtilsTest {

  @Test
  public void testSortList() {
    List<ListResultDTO> sortedList = SortListUtils.sortListCodes(buildListCodes());
    assertTrue("La liste générée est nulle.", !sortedList.isEmpty());

    assertValue(sortedList.get(0).getTitre(), "Code de l'artisanat");
    assertValue(sortedList.get(1).getTitre(), "Code de l'aviation civile");
    assertValue(sortedList.get(2).getTitre(), "Code civil");
    assertValue(sortedList.get(3).getTitre(), "Code de déontologie des architectes");
    assertValue(sortedList.get(4).getTitre(), "Code des douanes");
    assertValue(sortedList.get(5).getTitre(), "Code de l'éducation nationale");
    assertValue(sortedList.get(6).getTitre(), "Code de la légion d’honneur");
    assertValue(sortedList.get(7).getTitre(), "Livre des procédures pénales");
    assertValue(sortedList.get(8).getTitre(), "Code du service national");
    assertValue(sortedList.get(9).getTitre(), "Code de la voirie routière");

  }

  private void assertValue(String inputFromList, String expectedValue) {
    assertEquals(
        "La valeur attendue [" + expectedValue + "] ne correspond pas à ce qui fourni [" + inputFromList + "]",
        inputFromList, expectedValue);
  }

  private List<ListResultDTO> buildListCodes() {
    List<ListResultDTO> listCodes = new ArrayList<>();
    ListResultDTO element1 = new ListResultDTO();
    element1.setTitre("Code civil");
    listCodes.add(element1);
    ListResultDTO element2 = new ListResultDTO();
    element2.setTitre("Code du service national");
    listCodes.add(element2);
    ListResultDTO element3 = new ListResultDTO();
    element3.setTitre("Code des douanes");
    listCodes.add(element3);
    ListResultDTO element4 = new ListResultDTO();
    element4.setTitre("Code de l'artisanat");
    listCodes.add(element4);
    ListResultDTO element5 = new ListResultDTO();
    element5.setTitre("Code de l'éducation nationale");
    listCodes.add(element5);
    ListResultDTO element6 = new ListResultDTO();
    element6.setTitre("Code de déontologie des architectes");
    listCodes.add(element6);
    ListResultDTO element7 = new ListResultDTO();
    element7.setTitre("Livre des procédures pénales");
    listCodes.add(element7);
    ListResultDTO element8 = new ListResultDTO();
    element8.setTitre("Code de la voirie routière");
    listCodes.add(element8);
    ListResultDTO element9 = new ListResultDTO();
    element9.setTitre("Code de l'aviation civile");
    listCodes.add(element9);
    ListResultDTO element10 = new ListResultDTO();
    element10.setTitre("Code de la légion d’honneur");
    listCodes.add(element10);
    return listCodes;
  }
}
