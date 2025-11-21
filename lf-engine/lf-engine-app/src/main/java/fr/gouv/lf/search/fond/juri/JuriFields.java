package fr.gouv.lf.search.fond.juri;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;

public class JuriFields extends AbstractFondFields {

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
    Map<String, Float> map = new HashMap<>();
    switch (typeChamp) {
    case ALL:
      map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(), EsField.TITRE_LONG_SEARCH.getWeight());
      map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
      map.put(EsField.NUMERO_AFFAIRE_SEARCH.getEsFieldName(), EsField.NUMERO_AFFAIRE_SEARCH.getWeight());
      map.put(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName(), EsField.SOMMAIRE_ABSTRATS_SEARCH.getWeight());
      map.put(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName(),
          EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getWeight());
      map.put(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName(),
          EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getWeight());
      map.put(EsField.AVOCATS_SEARCH.getEsFieldName(), EsField.AVOCATS_SEARCH.getWeight());
      map.put(EsField.AVOCAT_GL_SEARCH.getEsFieldName(), EsField.AVOCAT_GL_SEARCH.getWeight());
      map.put(EsField.PRESIDENT_SEARCH.getEsFieldName(), EsField.PRESIDENT_SEARCH.getWeight());
      map.put(EsField.RAPPORTEUR_SEARCH.getEsFieldName(), EsField.RAPPORTEUR_SEARCH.getWeight());
      map.put(EsField.PRECEDENT_JURISPRUDENTIEL_SEARCH.getEsFieldName(),
          EsField.PRECEDENT_JURISPRUDENTIEL_SEARCH.getWeight());
      map.put(EsField.TEXTE_APPLIQUE_SEARCH.getEsFieldName(), EsField.TEXTE_APPLIQUE_SEARCH.getWeight());
      map.put(EsField.ECLI_SEARCH.getEsFieldName(), EsField.ECLI_SEARCH.getWeight());

      break;
    case TITLE:
      map.put(EsField.TITRE_LONG_SEARCH.getEsFieldName(), EsField.TITRE_LONG_SEARCH.getWeight());
      break;
    case TEXTE:
      map.put(EsField.TEXTE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getWeight());
      break;
    case NUM_AFFAIRE:
      map.put(EsField.NUMERO_AFFAIRE_SEARCH.getEsFieldName(), EsField.NUMERO_AFFAIRE_SEARCH.getWeight());
      break;
    case ABSTRATS:
      map.put(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName(), EsField.SOMMAIRE_ABSTRATS_SEARCH.getWeight());
      break;
    case RESUMES:
      map.put(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName(),
          EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getWeight());
      map.put(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName(),
          EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getWeight());
      break;
    case TITRE_LOI_DEF:
      map.put(EsField.TITRE_LOI_DEF.getEsFieldName(), EsField.TITRE_LOI_DEF.getWeight());
      break;
    case ECLI:
      map.put(EsField.ECLI_SEARCH.getEsFieldName(), EsField.ECLI_SEARCH.getWeight());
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
  public Map<String, Float> getFields(TargetType typeChamp, ResultConfiguration resultConfiguration) {
    return new HashMap<>();
  }

  @Override
  public String getDateField() {
    return "relevantDate";
  }

  public Map<String, Float> getFieldsForExactSearch(TargetType typeChamp) {
    // Recuperation dans l'ensemble des champs utilises pour la recherche sur tous
    // les contenus.
    Map<String, Float> fields = getFields(typeChamp);
    // Suppression du champ "numeroAffaire.search".
    fields.remove(EsField.NUMERO_AFFAIRE_SEARCH.getEsFieldName());
    // Ajout du champ "numeroAffaire" (le keyword).
    fields.put(EsField.NUMERO_AFFAIRE.getEsFieldName(), 20f);
    return fields;
  }
  @Override
  public Map<String, Float> getFieldsAggregation(TargetType typeChamp, NestedField nestedField) {
    return getFields(typeChamp, nestedField);
  }
}
