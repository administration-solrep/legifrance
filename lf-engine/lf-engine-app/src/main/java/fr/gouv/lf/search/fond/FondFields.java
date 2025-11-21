package fr.gouv.lf.search.fond;

import java.util.Map;
import java.util.function.Function;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.NestedField;

/**
 * Interface de configuration des champs d'un fond
 *
 * Elle permet de définir les champs à utiliser avec leur poids selon le type de
 * champ et le type de recherche choisi
 */
public interface FondFields {

  Map<String, Float> getFields(TargetType typeChamp);

  Map<String, Float> getFields(TargetType typeChamp, NestedField nestedField);

  Map<String, Float> getFields(TargetType typeChamp, ResultConfiguration resultConfiguration);

  Map<String, Float> getFieldsAggregation(TargetType typeChamp, NestedField nestedField);

  /**
   * Retourne un pointeur sur une méthode acceptant un TargetType et un
   * TypeRecherche, déjà configurée avec le NestedField passé en paramètre.
   *
   * Utilisé pour passer à n'importe quel builder une méthode lui permettant de
   * récupérer sa configuration sans avoir à savoir sur quel fond il travaille.
   *
   * L'idée est de mutualiser le code de génération de requête, qui est identique
   * que l'on travaille sur une requête nested principale, secondaire, ou une
   * agrégation.
   */
  Function<TargetType, Map<String, Float>> getLambdaToGetFields(NestedField nestedField);

  /**
   * Retourne un pointeur sur une méthode acceptant un TargetType et un
   * TypeRecherche, déjà configurée avec le ResultConfiguration passé en
   * paramètre.
   *
   * Utilisé pour passer à n'importe quel builder une méthode lui permettant de
   * récupérer sa configuration sans avoir à savoir sur quel fond il travaille
   *
   * L'idée est de mutualiser le code de génération de requête, qui est identique
   * que l'on travaille sur une requête nested principale, secondaire, ou une
   * agrégation.
   */
  Function<TargetType, Map<String, Float>> getLambdaToGetFields(ResultConfiguration rc);

  String getDateField();

  /**
   * Retourne la liste des champs à requêter dans le cadre d'une recherche exacte
   * @param typeChamp
   * @return
   */
  Map<String, Float> getFieldsForExactSearch(TargetType typeChamp);

}
