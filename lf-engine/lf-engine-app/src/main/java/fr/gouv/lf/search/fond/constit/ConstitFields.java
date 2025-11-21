package fr.gouv.lf.search.fond.constit;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class ConstitFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> map = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TITRE_LONG_SEARCH.getWeight());
        map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
        map.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
        map.put(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName(),
              EsField.SOMMAIRE_ABSTRATS_SEARCH.getWeight());
        map.put(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName(),
              EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getWeight());
        map.put(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName(),
              EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getWeight());
        map.put(EsField.NOR_SEARCH.getEsFieldName(), EsField.NOR_SEARCH.getWeight());
        break;
      case TITLE:
        map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TITRE_LONG_SEARCH.getWeight());
        break;
      case TEXTE:
        map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
        break;
      case NUM_AFFAIRE:
        map.put(EsField.NUMERO_AFFAIRE_SEARCH.getEsFieldName(),
              EsField.NUMERO_AFFAIRE_SEARCH.getWeight());
        break;
      case ABSTRATS:
        map.put(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName(),
              EsField.SOMMAIRE_ABSTRATS_SEARCH.getWeight());
        break;
      case RESUMES:
        map.put(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName(),
              EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getWeight());
        map.put(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName(),
              EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getWeight());
        break;
      case NUM_LOI_DEF:
        map.put(EsField.NUM_LOI_DEF_SEARCH.getEsFieldName(),
              EsField.NUM_LOI_DEF_SEARCH.getWeight());
        break;
      case TYPE_DECISION:
        map.put(EsField.TYPE_DECISION_SEARCH.getEsFieldName(),
              EsField.TYPE_DECISION_SEARCH.getWeight());
        break;
      case NUM_DEC:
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
