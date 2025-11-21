package fr.gouv.lf.search.fond.cnil;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class CnilFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> map = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TITRE_LONG_SEARCH.getWeight());
        map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
        map.put(EsField.NUM.getEsFieldName(), EsField.NUM.getWeight());
        map.put(EsField.NOR.getEsFieldName(), EsField.NOR.getWeight());
        break;
      case TITLE:
        map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TITRE_LONG_SEARCH.getWeight());
        break;
      case TEXTE:
        map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
        break;
      case NOR:
        map.put(EsField.NOR.getEsFieldName(), EsField.NOR.getWeight());
        break;
      case NUM_DELIB:
        map.put(EsField.NUM.getEsFieldName(), EsField.NUM.getWeight());
        break;
      default:
        break;
      }
      return map;
  }


  @Override
  public Map<String, Float> getFields(TargetType typeChamp, NestedField nestedField) {
      return new HashMap<>();
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp,
        ResultConfiguration resultConfiguration) {
      // TODO a implémenter lors de la migration vers la nouvelle requete
      return null;
  }

  @Override
  public String getDateField() {
      return "relevantDate";
  }


  @Override
  public Map<String, Float> getFieldsAggregation(TargetType typeChamp, NestedField nestedField) {
    return getFields(typeChamp, nestedField);
  }
}
