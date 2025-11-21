package fr.gouv.lf.www.list.utils;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import fr.gouv.lf.www.list.dto.ListResultDTO;

public class SortListUtils {

  public static List<ListResultDTO> sortListCodes(List<ListResultDTO> listCodes) {
    LinkedHashMap<String, ListResultDTO> hashMap = new LinkedHashMap<>();
    List<ListResultDTO> sortedList = new ArrayList<>();
    String titreTronque;

    for (ListResultDTO listResultDTO : listCodes) {
      titreTronque = listResultDTO.getTitre()
          .replace("Code des ", "")
          .replace("Code de la ", "")
          .replace("Code de l'", "")
          .replace("Code du ", "")
          .replace("Code de ", "")
          .replace("Code ", "")
          .toLowerCase();
      titreTronque = Normalizer
          .normalize(titreTronque, Normalizer.Form.NFD)
          .replaceAll("[^\\p{ASCII}]", "");
      hashMap.put(titreTronque, listResultDTO);
    }

    hashMap.entrySet()
        .stream()
        .sorted(Map.Entry.comparingByKey())
        .forEachOrdered(x -> sortedList.add(x.getValue()));

    return sortedList;
  }
}
