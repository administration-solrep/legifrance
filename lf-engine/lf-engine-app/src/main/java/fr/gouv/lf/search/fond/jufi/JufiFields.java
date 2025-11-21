package fr.gouv.lf.search.fond.jufi;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

/**
 * Definition des champs pour le fonds "Jurisprudence financiere".
 *
 * @author Sopra-Steria.
 */
public class JufiFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
    Map<String, Float> map = new HashMap<>();
    switch (typeChamp) {
    case ALL:
          map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
                EsField.TITRE_LONG_SEARCH.getWeight());
          map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
          map.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
          map.put(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName(),
                EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getWeight());
          map.put(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName(),
                EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getWeight());
          map.put(EsField.ECLI_SEARCH.getEsFieldName(), EsField.ECLI_SEARCH.getWeight());
          map.put(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName(),
                EsField.SOMMAIRE_ABSTRATS_SEARCH.getWeight());
          map.put(EsField.PRESIDENT_SEARCH.getEsFieldName(),
                EsField.PRESIDENT_SEARCH.getWeight());
          map.put(EsField.AVOCATS_SEARCH.getEsFieldName(),
                EsField.AVOCATS_SEARCH.getWeight());
          map.put(EsField.RAPPORTEUR_PUBLIC_SEARCH.getEsFieldName(),
                EsField.RAPPORTEUR_PUBLIC_SEARCH.getWeight());
          map.put(EsField.RAPPORTEUR_SEARCH.getEsFieldName(),
                EsField.RAPPORTEUR_SEARCH.getWeight());
          break;
    case TITLE:
          map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
                EsField.TITRE_LONG_SEARCH.getWeight());
          break;
    case TEXTE:
          map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
          break;
      case NUM_DEC:
          // Dans ce cas, on passe dans le Wildcard Query
          // --> on va donc utiliser le champ KEYWORD non analysé
          map.put(EsField.NUM.getEsFieldName(), EsField.NUM.getWeight());
          break;
      case ABSTRATS:
          map.put(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName(),
                EsField.SOMMAIRE_ABSTRATS_SEARCH.getWeight());
          break;
    default:
          break;
    }
    return map;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp, NestedField nestedField) {
    // TODO valoriser si necessaire ?
    return new HashMap<>();
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp, ResultConfiguration resultConfiguration) {
    // TODO valoriser si necessaire ?
    return new HashMap<>();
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
