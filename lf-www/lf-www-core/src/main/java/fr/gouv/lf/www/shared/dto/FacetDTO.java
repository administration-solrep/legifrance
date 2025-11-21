package fr.gouv.lf.www.shared.dto;

import java.io.Serializable;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.text.StringEscapeUtils;

import fr.gouv.lf.commons.core.EnumWithValue;

public class FacetDTO implements Serializable {
  /**
   *
   */
  private static final long serialVersionUID = 1L;
  /**
   * Champ sur lequel s'applique la facettes
   */
  private String typeField;
  /**
   * Valeurs de la facettes au format (valeur de la facette / nombre de résultats associés)
   *
   */
  private Map<Object, DetailFacetteDTO> values = new LinkedHashMap<>();

  private boolean hasSelectedValue;

  private boolean reverseOrder;

  public String getTypeField() {
      return typeField;
  }

  public void setTypeField(String field) {
      this.typeField = field;
  }

  public Map<Object, DetailFacetteDTO> getValues() {

      return values;

  }

  public Map<Object, DetailFacetteDTO> getSortedValues() {

      if (values.entrySet().isEmpty()
            || values.entrySet().stream().anyMatch(entry -> (entry.getKey() instanceof EnumWithValue
                  || entry.getKey().toString().equals(entry.getValue().getLabel())))) {
        return values;
      }
      final Collator instance = Collator.getInstance();
      // Cette instance permet de comparer les strings sans tenir compte des accents ou de la casse
      instance.setStrength(Collator.NO_DECOMPOSITION);

      return values.entrySet().stream()
        .sorted((v1, v2) -> instance.compare(v1.getValue().getLabel(),v2.getValue().getLabel()))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1,
                  LinkedHashMap::new));

  }

  public List<String> getAllLabels() {
      List<String> lstLabels = new ArrayList<>();
      for (DetailFacetteDTO detail : values.values()) {
        lstLabels.add(detail.getLabel());
      }
      return lstLabels;
  }

  public void setValues(Map<Object, DetailFacetteDTO> values) {
      this.values = values;
      checkIfThereAreSelectedValues();
  }

  public void checkIfThereAreSelectedValues() {
      hasSelectedValue = false;
      for (DetailFacetteDTO facet : values.values()) {
        if (facet.getCochee()) {
            hasSelectedValue = true;
        }
      }

  }

  public boolean getHasSelectedValue() {
      return hasSelectedValue;
  }

  public void updateFacets(String[] selectList) {
      hasSelectedValue = false;
      List<String> listeSelection = new ArrayList<>();
      if (selectList != null) {
        listeSelection = Arrays.asList(selectList);
      }
      for (Entry<Object, DetailFacetteDTO> entry : values.entrySet()) {
        if (listeSelection.contains(entry.getKey().toString())) {
            entry.getValue().setCochee(true);
            hasSelectedValue = true;
        } else {
            entry.getValue().setCochee(false);
        }
      }
  }

  public void updateFacetsChild(Object parent, String[] selectList) {
      List<String> listeSelection = new ArrayList<>();
      if (selectList != null) {
        listeSelection = Arrays.asList(selectList);
      }
      DetailFacetteDTO parentToUpdate = values.get(parent);
      if (parentToUpdate != null && parentToUpdate.getEnfants() != null) {
        for (Entry<String, DetailFacetteDTO> enfantKey : parentToUpdate.getEnfants().entrySet()) {
            DetailFacetteDTO enfant = enfantKey.getValue();
            if (listeSelection.contains(enfantKey.getKey())) {
              enfant.setCochee(true);
              hasSelectedValue = true;
            } else {
              enfant.setCochee(false);

            }
        }
      }
      checkIfThereAreSelectedValues();
  }

  public boolean isReverseOrder() {
      return reverseOrder;
  }

  public void setReverseOrder(boolean reverseOrder) {
      this.reverseOrder = reverseOrder;
  }

  public String getJsonFormat() {
      return toJson();
  }

  public String toJson() {
      StringBuilder str = new StringBuilder();
      str.append("[");
      int i = 0;
      Set<Entry<Object, DetailFacetteDTO>> sortedValuesEntrySet = this.getSortedValues().entrySet();
      for (Entry<Object, DetailFacetteDTO> elem : sortedValuesEntrySet) {
        if (i >= 1) {
            str.append(",");
        }
        i++;
        str.append("{");
        str.append("\"id\": \"select-filter-" + this.hashCode() + i + "\",");
        str.append(
              "\"label\": \"" + StringEscapeUtils.escapeJson(elem.getValue().getLabel()) + "\",");
        str.append("\"nb\": \"" + elem.getValue().getNombre() + "\",");
        str.append("\"type\": \"checkbox\",");
        str.append("\"value\": \"" + ((elem.getKey() instanceof String)
              ? StringEscapeUtils.escapeJson((String) elem.getKey())
              : elem.getKey()) + "\",");
        str.append("\"checked\": \"");
        if (elem.getValue().getCochee()) {
            str.append("checked");
        }
        str.append("\",");
        str.append("\"childs\": [");
        int j = 0;
        if (elem.getValue().getEnfants() != null) {
            for (Entry<String, DetailFacetteDTO> child : elem.getValue().getEnfants().entrySet()) {
              if (j >= 1) {
                  str.append(",");
              }
              j++;
              str.append("{");
              str.append("\"id\": \"select-filter-" + this.hashCode() + i + "-child" + j + "\",");
              str.append("\"label\": \""
                    + StringEscapeUtils.escapeJson(child.getValue().getLabel()) + "\",");
              str.append("\"nb\": \"" + child.getValue().getNombre() + "\",");
              str.append("\"type\": \"checkbox\",");
              str.append("\"value\": \"" + ((child.getKey() instanceof String)
                    ? StringEscapeUtils.escapeJson((String) child.getKey())
                    : child.getKey()) + "\",");
              str.append("\"checked\": \"");
              if (child.getValue().getCochee()) {
                  str.append("checked");
              }
              str.append("\"");
              str.append("}");
            }
        }

        str.append("]");
        str.append("}");
      }
      str.append("]");
      return str.toString();
  }
}
