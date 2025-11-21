package fr.gouv.lf.www.shared.dto;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import fr.gouv.lf.commons.core.EnumWithValue;

public class FacetCodeDTO extends FacetDTO{
  /**
   *
   */
  private static final long serialVersionUID = 1L;

  public FacetCodeDTO() {
    super();
  }
  public FacetCodeDTO(FacetDTO facette) {
    this.setValues(facette.getValues());
    this.setTypeField(facette.getTypeField());
  }

  /**
   * trie les facette Code par ordre alphabetique sans tenir compte du mot "code"
   */
  @Override
  public Map<Object, DetailFacetteDTO> getSortedValues() {

    if (this.getValues().entrySet().isEmpty()
        || this.getValues().entrySet().stream().anyMatch(entry -> (entry.getKey() instanceof EnumWithValue
        || entry.getKey().toString().equals(entry.getValue().getLabel())))) {
    return this.getValues();
    }
    return this.getValues().entrySet().stream()
          .sorted((v1, v2) -> sanitazeNormelizeCodeTitle(v1.getValue().getLabel())
              .compareTo(sanitazeNormelizeCodeTitle(v2.getValue().getLabel())))
              .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1,
                    LinkedHashMap::new));
  }

  /**
   * Supprime "code" et normalise les label d'une facette code
   * @param codeTitle
   * @return String titreTromqué
   */
  private static String sanitazeNormelizeCodeTitle(String codeTitle) {
    String titreTronque = codeTitle.replace("Code des ", "")
      .replace("Code de la ", "")
      .replace("Code de l'", "")
      .replace("Code du ", "")
      .replace("Code de ", "")
      .replace("Code ", "")
      .toLowerCase();
    titreTronque = Normalizer
        .normalize(titreTronque, Normalizer.Form.NFD)
        .replaceAll("[^\\p{ASCII}]", "");
    return titreTronque;
  }

}
