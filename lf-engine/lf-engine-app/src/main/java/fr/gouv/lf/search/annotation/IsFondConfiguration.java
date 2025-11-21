package fr.gouv.lf.search.annotation;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.search.fond.FondConfiguration;

/**
 * <b>Cette annotation permet d'indiquer qu'une class est une class de configuration de fond</b>
 * <p>
 * Elle ne devrait être positionnée que sur des implémentations de l'interface
 * {@link FondConfiguration}. L'interface est elle-même annotée et paramétrée pour être exclue de
 * la recherche tous les fonds.
 * </p>
 * <p>
 * L'annotation est obligatoire pour que le fond soit correctement géré dans la recherche tous les
 * contenus.
 * </p>
 * <p>
 * Cette annotation contient des paramètres pour gérer le comportement :
 * </p>
 * <ul>
 * <li><b>excludeInAllFondRequest</b> : s'il vaut true, ce fond sera exclu des requêtes transverses.
 * Au contraire, si il vaut false, le fond sera inclu
 * <li><b>allFondRequestGetDocumentsFieldsAndHighlightIndices</b> :
 * <p>
 * permet de définir une liste d'index pour la recherche tous les contenus différente de la
 * recherche normale pour ce fond. Ces index sont utilisés pour la requête de récupération des
 * champs et extraits pertinents du document.
 * </p>
 * <p>
 * Si il n'est pas défini, on utilise les index définis dans la configuration du fond
 * </p>
 * <li><b>allFondRequestGetDocumentsFieldsAndHighlightTypes</b> :
 * <p>
 * permet de définir une liste de types pour la recherche tous les contenus différente de la
 * recherche normale pour ce fond. Ces types sont utilisés pour la requête de récupération des
 * champs et extraits pertinents du document.
 * </p>
 * <p>
 * Si il n'est pas défini, on utilise les index définis dans la configuration du fond
 * </p>
 * <li><b>codesDuFondDansFacetteAllFacet</b> : définit pour la recherche dans tous les contenus, la
 * liste des valeurs de la facette Fond de {@link AllFacet} qui entraînent l'inclusion de ce fond
 * dans la requête
 * </ul>
 */
@Retention(RUNTIME)
@Target(TYPE)
public @interface IsFondConfiguration {

  boolean excludeInAllFondRequest();

  EsIndexEnum[] allFondRequestGetDocumentsFieldsAndHighlightIndices() default {};

  EsIndexEnum[] allFondRequestGetDocumentsFieldsAndHighlightTypes() default {};

  Fond[] codesDuFondDansFacetteAllFacet();

}
