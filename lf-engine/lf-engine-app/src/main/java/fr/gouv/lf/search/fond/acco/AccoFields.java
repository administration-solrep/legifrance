package fr.gouv.lf.search.fond.acco;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class AccoFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> map = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        map.put(EsField.TITRE_TEXTE_SEARCH.getEsFieldName(),
              EsField.TITRE_TEXTE_SEARCH.getWeight());
        map.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(),
              EsField.RAISON_SOCIALE_SEARCH.getWeight());
        map.put(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName(),
              EsField.ATTACHMENT_CONTENT_SEARCH.getWeight());
        map.put(EsField.CODE_APE_SEARCH.getEsFieldName(),
              EsField.CODE_APE_SEARCH.getWeight());
        map.put(EsField.SIRET_SEARCH.getEsFieldName(), EsField.SIRET_SEARCH.getWeight());
        map.put(EsField.THEMES_LIBELLE_SEARCH.getEsFieldName(),
              EsField.THEMES_LIBELLE_SEARCH.getWeight());
        map.put(EsField.NUMERO_SEARCH.getEsFieldName(), EsField.NUMERO_SEARCH.getWeight());
        break;
      case TITLE:
        map.put(EsField.TITRE_TEXTE_SEARCH.getEsFieldName(),
              EsField.TITRE_TEXTE_SEARCH.getWeight());
        break;
      case RAISON_SOCIALE:
        map.put(EsField.RAISON_SOCIALE_SEARCH.getEsFieldName(),
              EsField.RAISON_SOCIALE_SEARCH.getWeight());
        break;
      case IDCC:
        map.put(EsField.CODE_IDCC_SEARCH.getEsFieldName(), EsField.CODE_IDCC_SEARCH.getWeight());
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
      return "dateTexte";
  }

  @Override
  public Map<String, Float> getFieldsAggregation(TargetType typeChamp, NestedField nestedField) {
    return getFields(typeChamp, nestedField);
  }
}
