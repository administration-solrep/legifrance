package fr.gouv.lf.search.fond.kali;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class KaliFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> map = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TITRE_LONG_SEARCH.getWeight());
        map.put(EsField.CONTENEURS_NUMERO_SEARCH.getEsFieldName(),
              EsField.CONTENEURS_NUMERO_SEARCH.getWeight());
        map.put(EsField.MOTS_CLES_SEARCH.getEsFieldName(),
              EsField.MOTS_CLES_SEARCH.getWeight());
        map.put(EsField.ARTICLES_CONTENU_SEARCH.getEsFieldName(),
              EsField.ARTICLES_CONTENU_SEARCH.getWeight());
        map.put(EsField.CODE_NAF_OU_APE.getEsFieldName(),
              EsField.CODE_NAF_OU_APE.getWeight());
        map.put(EsField.NUMERO_BO_SEARCH.getEsFieldName(),
              EsField.NUMERO_BO_SEARCH.getWeight());
        map.put(EsField.NOR_SEARCH.getEsFieldName(), EsField.NOR_SEARCH.getWeight());
        map.put(EsField.ARTICLES_NUM_SEARCH.getEsFieldName(), EsField.ARTICLES_NUM_SEARCH.getWeight());
        map.put(EsField.DESCRIPTION_FUSION_HTML_SEARCH.getEsFieldName(), EsField.DESCRIPTION_FUSION_HTML_SEARCH.getWeight());
        break;
      case TITLE:
        map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(),
              EsField.TITRE_LONG_SEARCH.getWeight());
        break;
      case IDCC:
        map.put(EsField.CONTENEURS_NUMERO.getEsFieldName(),
              EsField.CONTENEURS_NUMERO.getWeight());
        break;
      case ARTICLE:
        map.put(EsField.ARTICLES_CONTENU_SEARCH.getEsFieldName(),
              EsField.ARTICLES_CONTENU_SEARCH.getWeight());
        map.put(EsField.ARTICLES_NUM_SEARCH.getEsFieldName(), EsField.ARTICLES_NUM_SEARCH.getWeight());
        break;
      case MOTS_CLES:
        map.put(EsField.MOTS_CLES_SEARCH.getEsFieldName(),
              EsField.MOTS_CLES_SEARCH.getWeight());
        break;
      case ADVANCED_TEXTE_ID:
        map.put(EsField.ID.getEsFieldName(),
              EsField.ID.getWeight());
        break;
      default:
        break;
      }
      return map;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp, NestedField nestedField) {
      Map<String, Float> map = new HashMap<>();
      if (NestedField.ARTICLES.equals(nestedField)) {
        switch (typeChamp) {
            case ALL:
              map.put(EsField.TITRE.getEsFieldName(nestedField),
                      EsField.TITRE.getWeight());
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
              break;
            case ARTICLE:
              map.put(EsField.CONTENU_SEARCH.getEsFieldName(nestedField),
                      EsField.CONTENU_SEARCH.getWeight());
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
      Map<String, Float> fields = new HashMap<>();
      if (ResultConfiguration.ARTICLES_KALI.equals(resultConfiguration)
            || ResultConfiguration.ARTICLES_KALI_ALL_FOND.equals(resultConfiguration)) {
        switch (typeChamp) {
        case ALL:
        case ARTICLE:
            fields.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());

            // on ne veut pas de recherche wildcard ici
            fields.put(EsField.NUM_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getWeight());
            break;
        default:
            break;
        }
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
