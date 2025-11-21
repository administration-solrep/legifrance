package fr.gouv.lf.search.fond.code;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class CodeDateFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> fields = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        putFieldToMap(EsField.TEXTE_SEARCH, fields);
        putFieldToMap(EsField.ARTICLES_NUM, fields);
        break;
      case TITLE:
        putFieldToMap(EsField.TITRE_LONG_SEARCH, fields);
        break;
      case TABLE:
        putFieldToMap(EsField.ARTICLES_PATH_TITLE_SEARCH, fields);
        break;
      case NUM_ARTICLE:
        fields.put(EsField.ARTICLES_NUM.getEsFieldName(), EsField.ARTICLES_NUM.getWeight());
        break;
      default:
        break;
      }
      return fields;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp, NestedField nestedField) {
      Map<String, Float> map = new HashMap<>();
      if (NestedField.ARTICLES.equals(nestedField)) {
        switch (typeChamp) {
            case ALL:
              map.put(EsField.NATURE.getEsFieldName(nestedField), EsField.NATURE.getWeight());
              map.put(EsField.TITRE_LONG_TEXTE.getEsFieldName(nestedField),// Attention ici nested c'est égal à quoi ?
                      EsField.TITRE_LONG_TEXTE.getWeight());
              map.put(EsField.CONTENU_SEARCH.getEsFieldName(nestedField),
                      EsField.CONTENU_SEARCH.getWeight());
              map.put(EsField.NOTA_SEARCH.getEsFieldName(nestedField),
                      EsField.NOTA_SEARCH.getWeight());
              // FIXME GST retablir doublé num/num_search si regression mantis 0011563
              // map.put(getFieldNameFromTypeRecherche(EsField.NUM, typeRecherche, nestedField),
              // EsField.ARTICLES_NUM.getWeight());
              map.put(EsField.NUM_SEARCH.getEsFieldName(nestedField),
                      EsField.ARTICLES_NUM_SEARCH.getWeight());
              map.put(EsField.PATH_TITLE_SEARCH.getEsFieldName(nestedField),
                      EsField.PATH_TITLE_SEARCH.getWeight());
              map.put(EsField.FULL_SECTIONS_TITRE.getEsFieldName(nestedField),
                      EsField.FULL_SECTIONS_TITRE.getWeight());
              break;
            case ARTICLE:
              map.put(EsField.CONTENU_SEARCH.getEsFieldName(nestedField),
                      EsField.CONTENU_SEARCH.getWeight());
              break;
            case NUM_ARTICLE:
              map.put(EsField.ARTICLE_NUM.getEsFieldName(), EsField.ARTICLE_NUM.getWeight());
              break;
            case TABLE:
              map.put(EsField.PATH_TITLE_SEARCH.getEsFieldName(nestedField), EsField.PATH_TITLE_SEARCH.getWeight());
              break;
            default:
              break;
        }
      }
      return map;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp,
        ResultConfiguration resultConfiguration) {
      if (ResultConfiguration.ARTICLES_LEGI.equals(resultConfiguration)
            || ResultConfiguration.ARTICLES_COMPUTED.equals(resultConfiguration)) {
        return getArticleFields(typeChamp);
      } else if (ResultConfiguration.TEXT_COMPUTED_HIGHLIGHT.equals(resultConfiguration)) {
        return getTextOnlyFields(typeChamp);
      }
      return new HashMap<>();
  }

  private Map<String, Float> getTextOnlyFields(TargetType typeChamp) {
      Map<String, Float> fields = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        putFieldToMap(EsField.TITRE_LONG_SEARCH, fields);
        break;
      case TITLE:
        putFieldToMap(EsField.TITRE_LONG_SEARCH, fields);
        break;
      default:
        break;
      }
      return fields;
  }

  private Map<String, Float> getArticleFields(TargetType typeChamp) {
      Map<String, Float> fields = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        putFieldToMap(EsField.NATURE, fields);
        putFieldToMap(EsField.TEXTE_SEARCH, fields);
        putFieldToMap(EsField.TITRE_TM_SEARCH, fields);
        putFieldToMap(EsField.SECTION_PARENT_TITRE_SEARCH, fields);
        putFieldToMap(EsField.TEXT_TITLE_TITRE_LONG_SEARCH, fields);
        putFieldToMap(EsField.FULL_SECTIONS_TITRE, fields);
        putFieldToMap(EsField.NOTA_SEARCH, fields);
        putFieldToMap(EsField.NUM_SEARCH, fields);
        putFieldToMap(EsField.NUM, fields);
        break;
      case ARTICLE:
        putFieldToMap(EsField.TEXTE_SEARCH, fields);

          // On ne veut pas de recherche wildcard dans les articles
          putFieldToMap(EsField.NUM_SEARCH, fields);
          break;
      case NUM_ARTICLE:

        // On veut la recherche wildcard dans les numéros d'articles
        putFieldToMap(EsField.NUM, fields);
        break;
      case TABLE:
        putFieldToMap(EsField.TITRE_TM_SEARCH, fields);
        putFieldToMap(EsField.SECTION_PARENT_TITRE_SEARCH, fields);
        putFieldToMap(EsField.FULL_SECTIONS_TITRE, fields);
        break;
      default:
        break;
      }
      return fields;
  }

  private void putFieldToMap(EsField esField, Map<String, Float> map) {
      map.put(esField.getEsFieldName(), esField.getWeight());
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
