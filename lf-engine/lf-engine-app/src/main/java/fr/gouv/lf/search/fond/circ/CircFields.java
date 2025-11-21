package fr.gouv.lf.search.fond.circ;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class CircFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> map = new HashMap<>();
      switch (typeChamp) {
      case ALL:
        map.put(EsField.TITRE_SEARCH.getEsFieldName(), EsField.TITRE_SEARCH.getWeight());
        map.put(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName(),
              EsField.ATTACHMENT_CONTENT_SEARCH.getWeight());

        map.put(EsField.NOR.getEsFieldName(), EsField.NOR.getWeight());

        map.put(EsField.RESUME_SEARCH.getEsFieldName(), EsField.RESUME_SEARCH.getWeight());
        map.put(EsField.NOTAHTML.getEsFieldName(), EsField.NOTAHTML.getWeight());
        map.put(EsField.CATEGORIES_SEARCH.getEsFieldName(),
              EsField.CATEGORIES_SEARCH.getWeight());
        map.put(EsField.AUTEUR_SEARCH.getEsFieldName(), EsField.AUTEUR_SEARCH.getWeight());
        map.put(EsField.DOMAINES_SEARCH.getEsFieldName(),
              EsField.DOMAINES_SEARCH.getWeight());
        map.put(EsField.MOTS_CLES_SEARCH.getEsFieldName(),
              EsField.MOTS_CLES_SEARCH.getWeight());
        map.put(EsField.AUTRES_MOTS_CLES_SEARCH.getEsFieldName(),
              EsField.AUTRES_MOTS_CLES_SEARCH.getWeight());
        map.put(EsField.MINISTERE_DEPOSANT_SEARCH.getEsFieldName(),
              EsField.MINISTERE_DEPOSANT_SEARCH.getWeight());
        map.put(EsField.UTILISATEUR_MINISTERE_DEPOSANT_SEARCH.getEsFieldName(),
              EsField.UTILISATEUR_MINISTERE_DEPOSANT_SEARCH.getWeight());
        map.put(EsField.DESTINATAIRES_SEARCH.getEsFieldName(),
              EsField.DESTINATAIRES_SEARCH.getWeight());
        map.put(EsField.SIGNATAIRE_SEARCH.getEsFieldName(),
              EsField.SIGNATAIRE_SEARCH.getWeight());
        map.put(EsField.NUMERO_INTERNE_SEARCH.getEsFieldName(),
              EsField.NUMERO_INTERNE_SEARCH.getWeight());
        map.put(EsField.TEXTE_REF_SEARCH.getEsFieldName(),
              EsField.TEXTE_REF_SEARCH.getWeight());
        map.put(EsField.REF_PUBLI_SEARCH.getEsFieldName(),
              EsField.REF_PUBLI_SEARCH.getWeight());
        break;
      case TITLE:
        map.put(EsField.TITRE_SEARCH.getEsFieldName(), EsField.TITRE_SEARCH.getWeight());
        break;
      case TEXTE:
        map.put(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName(),
              EsField.ATTACHMENT_CONTENT_SEARCH.getWeight());
        break;
      case NOR:
        map.put(EsField.NOR_SEARCH.getEsFieldName(), EsField.NOR_SEARCH.getWeight());
        break;
      case NUMERO_INTERNE:
        map.put(EsField.NUMERO_INTERNE.getEsFieldName(),
              EsField.NUMERO_INTERNE.getWeight());
        break;
      case TEXTE_REF:
        map.put(EsField.TEXTE_REF_SEARCH.getEsFieldName(),
              EsField.TEXTE_REF_SEARCH.getWeight());
        break;
      case REF_PUBLI:
        map.put(EsField.REF_PUBLI.getEsFieldName(), EsField.REF_PUBLI.getWeight());
        break;
      case RESUME_CIRC:
        map.put(EsField.RESUME_SEARCH.getEsFieldName(), EsField.RESUME_SEARCH.getWeight());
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
