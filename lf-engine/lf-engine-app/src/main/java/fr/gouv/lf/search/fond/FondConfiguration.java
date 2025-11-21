package fr.gouv.lf.search.fond;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.engine.api.model.response.search.SearchAdditionalResult;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.ChampBuilder;
import fr.gouv.lf.search.builder.CritereBuilder;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.builder.RequestAndQueryBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.code.CodeStateConfiguration;
import fr.gouv.lf.search.service.BoosterService;
import fr.gouv.lf.search.util.QueryBuilderUtils;

/*
 * <b>Interface pour configurer un fond</b>
 * <p>
 * Elle permet de récupérer les paramètres du fond comme, les index utilisés, les types, le tri de
 * la réponse, les aggrégats ...
 * <p>
 * Cette interface permet de définir aussi les builder à utiliser pour générer les requêtes vers ce
 * fond.
 * <p>
 * Par défaut, elle possède l'annotation {@link IsFondConfiguration} paramétrée pour être exclu dans
 * la recherche transverse et n'écraser ni les index ni les types du fond
 */
@IsFondConfiguration(excludeInAllFondRequest = true, codesDuFondDansFacetteAllFacet = {})
public interface FondConfiguration {

  ImmutableSet<String> getSearchIndices();

  ImmutableSet<String> getIndices();

  ImmutableSet<String> getOrigines();

  ImmutableSet<String> getNatures();

  ImmutableSet<String> getEtats();

  ImmutableSet<HighlightFieldConfiguration> getHighlightFields();

  ImmutableMap<String, Aggregation> getAggregations();

  List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche);

  SortOptions[] buildSort(String sortName);

  ImmutableSet<EnumFacet> getFacettes();

  RequestAndQueryBuilder getRequestAndQueryBuilder();

  FilterBuilder getFilterBuilder();

  CritereBuilder getCritereBuilder();

  ChampBuilder getChampBuilder();

  FondFields getFondFields();

  BoosterService boosterService = new BoosterService();

  // TODO il faut pouvoir définir si on doit forcer la requête mais si l'utilisateur
  // n'a sélectionné aucun champ de recherche correspondant à cette requête secondaire
  ImmutableSet<ResultConfiguration> getResultsConfigurations();

  default String getNaturesField() {
      return EsField.NATURE.getEsFieldName();
  }

  default String getOriginesField() {
      return EsField.ORIGINE.getEsFieldName();
  }

  default String getEtatsField() {
        return EsField.ETAT.getEsFieldName();
  }

  /**
   * Si cette méthode retourne Optional.empty() nous ne sommes pas dans le cas d'aggrégations sur
   * des champs nested et on utilise {@link FondConfiguration#getAggregations()}
   */
  Optional<FilteredAggregationBuilder> getFilteredAggregationBuilder();


  /**
   * Retourne le queryBuilder des champs à exclure de la requete transverse
   */
  default Optional<Query> getMustNotQueryForAllRequest() {
    return Optional.empty();
  }


  /**
   * Construit une recherche libre sur un autre index que celui du fond
   * @param searchResponse
   * @return
   */
  default Optional<SearchRequest> getJoinedSearchRequest(SearchResponseDTO searchResponse) {
    return Optional.empty();
  }


  /**
   * Transform les résultats de la recherche jointe
   * @param sh
   * @return
   */
  default Optional<SearchAdditionalResult> transformResult(Hit<?> sh) {
    return Optional.empty();
  }

  AbstractSearchFactory getFactory();

  ImmutableSet<NestedConfiguration> getNestedConfigurations();

  NestedFilterBuilder getNestedFilterBuilder();

  ImmutableSet<String> getAliases();

  ImmutableSet<String> getIncludeFields();

  ImmutableSet<String> getExcludeFields();

  ImmutableSet<String> getStoredFields();

  ImmutableSet<String> getDocValueFields();

  ImmutableSet<String> getExcludeFieldsFromChampsDTO(RechercheSpecifiqueDTO recherche);

  default Query aucunDesMotsChampsTexteQueryBuilder(Map<String, Float> fields, CritereDTO critere,
      Operator orOperator, TypeRecherche typeRecherche, String dateField,TargetType typeChamp) {
    return DefaultCritereBuilder.simpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField);
  }

  default Query aucunDesMotsChampsArticleQueryBuilder(Map<String, Float> fields, CritereDTO critere,
      Operator orOperator, TypeRecherche typeRecherche, String dateField,TargetType typeChamp) {
    return DefaultCritereBuilder.simpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField);
  }

  default Query tousLesMotsDansUnChampChampTexteQueryBuilder(Map<String, Float> fields, CritereDTO critere,
      Operator allWordsQueryOperator, String dateField,TargetType typeChamp) {
    return QueryBuilderUtils.buildAllWordsQuery(critere, fields, allWordsQueryOperator,
              dateField).build()._toQuery();
  }

  default Query tousLesMotsDansUnChampChampArticleQueryBuilder(Map<String, Float> fields, CritereDTO critere,
      Operator allWordsQueryOperator, String dateField,TargetType typeChamp) {
    return QueryBuilderUtils.buildAllWordsQuery(critere, fields, allWordsQueryOperator,
              dateField).build()._toQuery();
  }

  /**
   * Methode permettant l'ajout de filtres supplementaires dans une requete existante.
   *
   * S'utilise en combinaison avec la methode {@code addFiltersToQuery} definie ci-dessous.
   * Valorisee a {@code false} par defaut et passee a {@code true} dans les classes de configuration
   * qui en ont besoin.
   * @return {@code false} par defaut, {@code true} si surcharge dans la classe de configuration dediee.
   */
  default boolean needMoreFilters() {
    return false;
  }

  /**
   * Methode permettant de retourner une requete comportant de nouveaux filtres.
   * Par defaut, retourne la requete d'origine, des surcharges peuvent etre faite dans la classe
   * de configuration dediee. (Exemple dans {@link CodeStateConfiguration}).
   *
   * @param originQuery Requete {@code BoolQueryBuilder} generee.
   * @param filters Filtres de recherche (provenant de valeurs saisies dans les facettes).
   * @return Par defaut, la requete d'origine et si surcharge, la requete avec de nouveaux filtres.
   */
  default Query addFiltersToQuery(BoolQuery.Builder originQuery, List<FiltreDTO> filters) {
    return originQuery.build()._toQuery();
  }

}
