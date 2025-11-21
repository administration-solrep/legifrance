package fr.gouv.lf.search.fond.jorf;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class JorfFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> fields = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        putFieldToMap(EsField.TITRE_LONG_SEARCH, fields);
        putFieldToMap(EsField.TEXTE_SEARCH, fields);
        putFieldToMap(EsField.NOTICE_SEARCH, fields);
        putFieldToMap(EsField.VISAS_SEARCH, fields);
        putFieldToMap(EsField.NOTA_SEARCH, fields);
        putFieldToMap(EsField.NOR, fields);
        putFieldToMap(EsField.ARTICLES_CONTENU_SEARCH, fields);
        putFieldToMap(EsField.ARTICLES_PATH_TITLE_SEARCH, fields);
        fields.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
        putFieldToMap(EsField.TRAVAUX_SEARCH, fields);
        putFieldToMap(EsField.LEGI_SIGNATAIRE_SEARCH, fields);
        putFieldToMap(EsField.RESUME_SEARCH, fields);
        putFieldToMap(EsField.MOTS_CLES_SEARCH, fields);
        putFieldToMap(EsField.APPELLATIONS_SEARCH, fields);
        putFieldToMap(EsField.APPELLATIONS_SUGGEST, fields);
        break;
      case TITLE:
        putFieldToMap(EsField.TITRE_LONG_SEARCH, fields);
        break;
      case VISA_NOTICE:
        putFieldToMap(EsField.NOTICE_SEARCH, fields);
        putFieldToMap(EsField.VISAS_SEARCH, fields);
        break;
      case VISA:
        putFieldToMap(EsField.VISAS_SEARCH, fields);
        break;
      case NOTICE:
        putFieldToMap(EsField.NOTICE_SEARCH, fields);
        break;
      case NOR:
        putFieldToMap(EsField.NOR_SEARCH, fields);
        break;
      case ADVANCED_TEXTE_ID:
        putFieldToMap(EsField.ID, fields);
        break;
      case NUM:
        fields.put(EsField.NUM.getEsFieldName(), EsField.NUM.getWeight());
        break;
      case NOTA:
        putFieldToMap(EsField.NOTA_SEARCH, fields);
        break;
      case ARTICLE:
        putFieldToMap(EsField.ARTICLES_CONTENU_SEARCH, fields);
        break;
      case NUM_ARTICLE:
        putFieldToMap(EsField.ARTICLES_NUM, fields);
        break;
      case TRAVAUX_PREP:
        putFieldToMap(EsField.TRAVAUX_SEARCH, fields);
        break;
      case SIGNATURE:
        putFieldToMap(EsField.LEGI_SIGNATAIRE_SEARCH, fields);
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
              map.put(EsField.TITRE_LONG_TEXTE.getEsFieldName(nestedField),
                      EsField.TITRE_LONG_TEXTE.getWeight());
              map.put(EsField.CONTENU_SEARCH.getEsFieldName(nestedField),
                      EsField.CONTENU_SEARCH.getWeight());
              map.put(EsField.NOTA_SEARCH.getEsFieldName(nestedField),
                      EsField.NOTA_SEARCH.getWeight());
              map.put(EsField.NUM_SEARCH.getEsFieldName(nestedField),
                      EsField.ARTICLES_NUM_SEARCH.getWeight());
              map.put(EsField.PATH_TITLE_SEARCH.getEsFieldName(nestedField),
                      EsField.PATH_TITLE_SEARCH.getWeight());
              break;
            case ARTICLE:
              map.put(EsField.CONTENU_SEARCH.getEsFieldName(nestedField),
                      EsField.CONTENU_SEARCH.getWeight());
              break;
            case NUM_ARTICLE:
                map.put(EsField.ARTICLE_NUM.getEsFieldName(), EsField.ARTICLE_NUM.getWeight());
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
      if (ResultConfiguration.ARTICLES_JORF.equals(resultConfiguration)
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
        putFieldToMap(EsField.NOTICE_SEARCH, fields);
        putFieldToMap(EsField.VISAS_SEARCH, fields);
        putFieldToMap(EsField.NOR, fields);
        putFieldToMap(EsField.NOTA_SEARCH, fields);
        putFieldToMap(EsField.TEXTE_SEARCH, fields);
        fields.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
        putFieldToMap(EsField.TRAVAUX_SEARCH, fields);
        putFieldToMap(EsField.LEGI_SIGNATAIRE_SEARCH, fields);
        break;
      case TITLE:
        putFieldToMap(EsField.TITRE_LONG_SEARCH, fields);
        break;
      case VISA_NOTICE:
        putFieldToMap(EsField.NOTICE_SEARCH, fields);
        putFieldToMap(EsField.VISAS_SEARCH, fields);
        break;
      case VISA:
        putFieldToMap(EsField.VISAS_SEARCH, fields);
        break;
      case NOTICE:
        putFieldToMap(EsField.NOTICE_SEARCH, fields);
        break;
      case NUM:
        fields.put(EsField.NUM.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
        break;
      case NOTA:
        putFieldToMap(EsField.NOTA_SEARCH, fields);
        break;
      case NOR:
        putFieldToMap(EsField.NOR, fields);
        break;
      case ADVANCED_TEXTE_ID:
        putFieldToMap(EsField.ID, fields);
        break;
      case TRAVAUX_PREP:
        putFieldToMap(EsField.TRAVAUX_SEARCH, fields);
        break;
      case SIGNATURE:
        putFieldToMap(EsField.LEGI_SIGNATAIRE_SEARCH, fields);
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
        putFieldToMap(EsField.TEXTE_SEARCH, fields);
        putFieldToMap(EsField.NUM_SEARCH, fields);
        putFieldToMap(EsField.TITRE_TM_SEARCH, fields);
        break;
      case ARTICLE:
        putFieldToMap(EsField.TEXTE_SEARCH, fields);

        // on ne veut pas de recherche wildcard en /article
        fields.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
        break;
      case NUM_ARTICLE:

        // On veut la recherche wildcard dans les numéros d'articles
        putFieldToMap(EsField.NUM, fields);
        break;
      case TABLE:
        putFieldToMap(EsField.TITRE_TM_SEARCH, fields);
        break;
      default:
        break;
      }
      return fields;
  }
  @Override
  public String getDateField() {
      return "relevantDate";
  }

  private void putFieldToMap(EsField esField, Map<String, Float> map) {
      map.put(esField.getEsFieldName(), esField.getWeight());
  }

  @Override
  public Map<String, Float> getFieldsAggregation(TargetType typeChamp, NestedField nestedField) {
    return getFields(typeChamp, nestedField);
  }
}
