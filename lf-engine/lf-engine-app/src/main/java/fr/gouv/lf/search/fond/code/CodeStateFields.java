package fr.gouv.lf.search.fond.code;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class CodeStateFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> map = new HashMap<>();
      switch (typeChamp) {
      case TITLE:
        map.put(EsField.TEXT_TITLES_TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TEXT_TITLES_TITRE_LONG_SEARCH.getWeight());
        break;
      case NUM_ARTICLE:
        map.put(EsField.ARTICLES_NUM.getEsFieldName(), EsField.ARTICLES_NUM.getWeight());
        break;
      case TABLE:
        map.put(EsField.ARTICLES_TITRE_TM_SEARCH.getEsFieldName(),
              EsField.ARTICLES_TITRE_TM_SEARCH.getWeight());
        map.put(EsField.FULL_SECTIONS_TITRE.getEsFieldName(),
              EsField.FULL_SECTIONS_TITRE.getWeight());
        break;

      default:
        break;
      }
      return map;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp, NestedField nestedField) {
      if (NestedField.ARTICLES.equals(nestedField)) {
        return getArticleFields(typeChamp, nestedField);
      }
      return new HashMap<>();
  }

  private Map<String, Float> getArticleFields(TargetType typeChamp, NestedField nestedField) {
      Map<String, Float> map = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        map.put(EsField.NATURE.getEsFieldName(nestedField), EsField.NATURE.getWeight());
        map.put(EsField.TEXTE_SEARCH.getEsFieldName(nestedField),
                EsField.TEXTE_SEARCH.getWeight());
          map.put(EsField.NUM_SEARCH.getEsFieldName(nestedField),
                EsField.NUM_SEARCH.getWeight());
          map.put(EsField.TITRE_TM_SEARCH.getEsFieldName(nestedField),
                EsField.TITRE_TM_SEARCH.getWeight());
          map.put(EsField.CONTEXT_TITRE_TEXTE_TITRE_SEARCH.getEsFieldName(nestedField),
                EsField.CONTEXT_TITRE_TEXTE_TITRE_SEARCH.getWeight());
          map.put(EsField.NOTA_SEARCH.getEsFieldName(nestedField),
                EsField.NOTA_SEARCH.getWeight());
          break;
      case ARTICLE:
        map.put(EsField.TEXTE_SEARCH.getEsFieldName(nestedField),
              EsField.TEXTE_SEARCH.getWeight());
        break;
      case TABLE:
        map.put(EsField.ARTICLES_CONTEXT_TITRE_TM_SEARCH.getEsFieldName(),
                EsField.ARTICLES_CONTEXT_TITRE_TM_SEARCH.getWeight());
      break;
      case NUM_ARTICLE:
          map.put(EsField.ARTICLE_NUM.getEsFieldName(), EsField.ARTICLE_NUM.getWeight());
          break;
      default:
        break;
      }
      return map;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp,
        ResultConfiguration resultConfiguration) {
      if (ResultConfiguration.ARTICLES_LEGI.equals(resultConfiguration)) {
        return getArticleFields(typeChamp, resultConfiguration);
      }
      if (ResultConfiguration.LEGI.equals(resultConfiguration)
            || ResultConfiguration.LEGI_HIGHLIGHT.equals(resultConfiguration)) {
        return getTexteFields(typeChamp, resultConfiguration);
      }
      return new HashMap<>();
  }

  private Map<String, Float> getTexteFields(TargetType typeChamp,
        ResultConfiguration resultConfiguration) {
      Map<String, Float> fields = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        fields.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(), EsField.TITRE_LONG_SEARCH.getWeight());
        fields.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
        break;
      case TITLE:
        fields.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(), EsField.TITRE_LONG_SEARCH.getWeight());
        break;

      default:
        break;
      }
      return fields;
  }
  private Map<String, Float> getArticleFields(TargetType typeChamp,
        ResultConfiguration resultConfiguration) {
      Map<String, Float> fields = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        fields.put(EsField.NATURE.getEsFieldName(), EsField.NATURE.getWeight());
        fields.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
        // On ne veut pas de recherche wildcard par article
        fields.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
        fields.put(EsField.NOTA_SEARCH.getEsFieldName(), EsField.NOTA_SEARCH.getWeight());
        fields.put(EsField.TITRE_TM_SEARCH.getEsFieldName(), EsField.TITRE_TM_SEARCH.getWeight());
        fields.put(EsField.TEXT_TITLE_TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TEXT_TITLE_TITRE_LONG_SEARCH.getWeight());
        fields.put(EsField.SECTION_PARENT_TITRE_SEARCH.getEsFieldName(),
              EsField.SECTION_PARENT_TITRE_SEARCH.getWeight());
        fields.put(EsField.FULL_SECTIONS_TITRE.getEsFieldName(),
              EsField.FULL_SECTIONS_TITRE.getWeight());
        break;
      case ARTICLE:
          fields.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());

          // On ne veut pas de recherche wildcard par article
          fields.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
          break;
      case NUM_ARTICLE:

        // On veut la recherche wildcard dans les numéros d'articles
        fields.put(EsField.NUM.getEsFieldName(), EsField.NUM.getWeight());
        break;
      case TABLE:
        fields.put(EsField.TITRE_TM_SEARCH.getEsFieldName(), EsField.TITRE_TM_SEARCH.getWeight());
        fields.put(EsField.SECTION_PARENT_TITRE_SEARCH.getEsFieldName(),
              EsField.SECTION_PARENT_TITRE_SEARCH.getWeight());
        fields.put(EsField.FULL_SECTIONS_TITRE.getEsFieldName(),
              EsField.FULL_SECTIONS_TITRE.getWeight());
        break;
      default:
        break;
      }
      return fields;
  }

  @Override
  public String getDateField() {
      return null;
  }

  @Override
  public Map<String, Float> getFieldsAggregation(TargetType typeChamp, NestedField nestedField) {
    return getFields(typeChamp, nestedField);
  }
}
