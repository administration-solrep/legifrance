package fr.gouv.lf.search.builder.defaut;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SearchType;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.msearch.MultisearchBody;
import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import com.google.common.base.Predicates;
import com.google.common.collect.ImmutableSet;
import com.google.common.primitives.Ints;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.builder.RequestAndQueryBuilder;
import fr.gouv.lf.search.builder.highlight.HighlightClauseBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DefaultRequestAndQueryBuilder implements RequestAndQueryBuilder {

  protected RechercheSpecifiqueDTO recherche;
  protected FondConfiguration fondConfiguration;
  protected boolean forAllFondsSearch = false;

  public DefaultRequestAndQueryBuilder(FondConfiguration fondConfiguration) {
    this.fondConfiguration = fondConfiguration;
  }

  @Override
  public RequestAndQueryBuilder withFond(RechercheSpecifiqueDTO recherche) {
    this.recherche = recherche;
    return this;
  }

  @Override
  public SearchRequest.Builder generateSearchRequest() {
    assertBuilderComplete();
    SearchRequest.Builder sourceBuilder = new SearchRequest.Builder();
    sourceBuilder.trackTotalHits(th -> th.enabled(true));
    BoolQuery.Builder query = generateQuery(true);
    addFacetFilters(query, null);
    Query updatedQuery = completeQueryIfNeeded(query);
    sourceBuilder.query(updatedQuery);

    if (!fondConfiguration.getIncludeFields().isEmpty()) {
      List<String> includes = new ArrayList<>(fondConfiguration.getIncludeFields());
      List<String> excludes = new ArrayList<>(fondConfiguration.getExcludeFields());
      sourceBuilder.source(sc -> sc.filter(sf -> sf.includes(includes).excludes(excludes)));
    } else {
      sourceBuilder.source(sc -> sc.fetch(false));
    }

    fondConfiguration.getStoredFields().forEach(sourceBuilder::storedFields);
    fondConfiguration.getDocValueFields().forEach(value -> sourceBuilder.docvalueFields(faf -> faf.field(value)));
    // Verification si on dispose de champs ES a exclure a partir des parametres de // recherche.
    addExcludeFieldsFromChampsDTO(sourceBuilder);
    final Optional<FilteredAggregationBuilder> filteredAggregationBuilder = fondConfiguration.getFilteredAggregationBuilder();
    if (filteredAggregationBuilder.isPresent()) {
      FilteredAggregationBuilder aggregationBuilder = filteredAggregationBuilder.get().withRecherche(recherche);
      aggregationBuilder.build().forEach(sourceBuilder::aggregations);
    } else {
      fondConfiguration.getAggregations().forEach(sourceBuilder::aggregations);
    }

    if (CollectionUtils.isNotEmpty(fondConfiguration.getBoost(recherche))) {
      addFunctionScoreQuery(sourceBuilder, updatedQuery);
    }

    // Ajout highlightFields
    addHighlightFields(sourceBuilder);

    // Pagination
    int from = getFrom();
    int size = getSize();
    sourceBuilder.from(from);
    sourceBuilder.size(size);

    SortOptions[] buildSort = fondConfiguration.buildSort(recherche.getSort());
    if (buildSort != null) {
      for (SortOptions sortBuilder : buildSort) {
        sourceBuilder.sort(sortBuilder);
      }
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if (StringUtils.isNotEmpty(recherche.getSort()) && StringUtils.isNotEmpty(
      recherche.getSecondSort())) {
      SortOptions[] buildSecondSort = fondConfiguration.buildSort(recherche.getSecondSort());
      if (buildSecondSort != null && buildSecondSort.length > 0) {
        sourceBuilder.sort(buildSecondSort[0]);
      }
    }

    Set<String> indices = fondConfiguration.getSearchIndices();
    sourceBuilder.index(indices.stream().toList());
    sourceBuilder.searchType(SearchType.DfsQueryThenFetch);
    return sourceBuilder;
  }

  /**
   * Methode permettant de completer la requete generee si cela est precisee par la methode
   * {@code needMoreFilters()}.
   *
   * @param builder
   *     Requete d'origine.
   * @return Si la methode {@code needMoreFilters()} retourne {@code true} : la requete mise a jour,
   *     sinon:  la requete d'origine.
   */
  private Query completeQueryIfNeeded(BoolQuery.Builder builder) {
    return this.fondConfiguration.needMoreFilters() ? this.fondConfiguration.addFiltersToQuery(
      builder, this.recherche.getFiltres()) : builder.build()._toQuery();
  }

  /**
   * Methode permettant d'ajouter la fonction de scoring.
   *
   * @param sourceBuilder
   *     SourceBuilder de la requete de recherche.
   * @param query
   *     Requete d'origine.
   */
  private void addFunctionScoreQuery(MultisearchBody.Builder sourceBuilder, Query query) {
    Stream<FunctionScore> streamFilterFunction = fondConfiguration.getBoost(recherche).stream();
    sourceBuilder.query(q -> q
      .functionScore(fs -> fs
        .query(query)
        .functions(streamFilterFunction.toList())
        .boostMode(FunctionBoostMode.Multiply)
      )
    );
  }

  /**
   * Methode permettant d'ajouter la fonction de scoring.
   *
   * @param sourceBuilder
   *     SourceBuilder de la requete de recherche.
   * @param query
   *     Requete d'origine.
   */
  private void addFunctionScoreQuery(SearchRequest.Builder sourceBuilder, Query query) {
    Stream<FunctionScore> streamFilterFunction = fondConfiguration.getBoost(recherche).stream();
    sourceBuilder.query(q -> q
      .functionScore(fs -> fs
        .query(query)
        .functions(streamFilterFunction.toList())
        .boostMode(FunctionBoostMode.Multiply)
      )
    );
  }

  /**
   * Methode permettant d'ajouter des champs d'exclusion lorsque cela est necessaire. Les champs
   * supplementaires sont decrits dans la classe de configuration dedie et accessibles via la
   * methode getExcludeFieldsFromChampsDTO.
   *
   * @param sourceBuilder
   *     SourceBuilder cible.
   */
  private void addExcludeFieldsFromChampsDTO(SearchRequest.Builder sourceBuilder) {
    ImmutableSet<String> excludeFields = this.fondConfiguration.getExcludeFieldsFromChampsDTO(
      this.recherche);
    if (!excludeFields.isEmpty()) {
      ImmutableSet<String> origDocFields = this.fondConfiguration.getDocValueFields();
      ImmutableSet.Builder<String> updatedDocFieldsBuilder = new ImmutableSet.Builder<>();
      for (String docField : origDocFields) {
        if (!excludeFields.contains(docField)) {
          updatedDocFieldsBuilder.add(docField);
        }
      }
      ImmutableSet<String> updatedDocFields = updatedDocFieldsBuilder.build();
      // Mise a jour des docFields.
      sourceBuilder.docvalueFields(updatedDocFields.stream().map(field -> FieldAndFormat.of(faf -> faf.field(field))).toList());
    }
  }

  /**
   * Methode permettant d'ajouter des champs d'exclusion lorsque cela est necessaire. Les champs
   * supplementaires sont decrits dans la classe de configuration dedie et accessibles via la
   * methode getExcludeFieldsFromChampsDTO.
   *
   * @param sourceBuilder
   *     SourceBuilder cible.
   */
  private void addExcludeFieldsFromChampsDTO(MultisearchBody.Builder sourceBuilder) {
    ImmutableSet<String> excludeFields = this.fondConfiguration.getExcludeFieldsFromChampsDTO(
      this.recherche);
    if (!excludeFields.isEmpty()) {
      ImmutableSet<String> origDocFields = this.fondConfiguration.getDocValueFields();
      ImmutableSet.Builder<String> updatedDocFieldsBuilder = new ImmutableSet.Builder<>();
      for (String docField : origDocFields) {
        if (!excludeFields.contains(docField)) {
          updatedDocFieldsBuilder.add(docField);
        }
      }
      ImmutableSet<String> updatedDocFields = updatedDocFieldsBuilder.build();
      // Mise a jour des docFields.
      sourceBuilder.docvalueFields(updatedDocFields.stream().map(field -> FieldAndFormat.of(faf -> faf.field(field))).toList());
    }
  }

  @Override
  public RequestItem.Builder generateSearchRequest(EnumFacet facet) {
    assertBuilderComplete();

    RequestItem.Builder sourceBuilder = new RequestItem.Builder();

    MultisearchBody.Builder body = new MultisearchBody.Builder().trackTotalHits(tth -> tth.enabled(true));

    BoolQuery.Builder builder = generateQuery(true);
    addFacetFilters(builder, facet);
    Query updatedQuery = completeQueryIfNeeded(builder);
    body.query(updatedQuery);

    if (!fondConfiguration.getIncludeFields().isEmpty()) {
      List<String> includes = new ArrayList<>(fondConfiguration.getIncludeFields());
      List<String> excludes = new ArrayList<>(fondConfiguration.getExcludeFields());
      body.source(sc -> sc.filter(sf -> sf.includes(includes).excludes(excludes)));
    } else {
      body.source(sc -> sc.fetch(false));
    }

    fondConfiguration.getStoredFields().forEach(body::storedFields);
    fondConfiguration.getDocValueFields().forEach(value -> body.docvalueFields(faf -> faf.field(value)));
    // Verification si on dispose de champs ES a exclure a partir des parametres de
    // recherche.
    addExcludeFieldsFromChampsDTO(body);
    final Optional<FilteredAggregationBuilder> filteredAggregationBuilder = fondConfiguration.getFilteredAggregationBuilder();
    if (filteredAggregationBuilder.isPresent()) {
      FilteredAggregationBuilder aggregationBuilder = filteredAggregationBuilder.get().withRecherche(recherche);
      aggregationBuilder.build().forEach(body::aggregations);
    } else {
      fondConfiguration.getAggregations().forEach(body::aggregations);
    }

    if (CollectionUtils.isNotEmpty(fondConfiguration.getBoost(recherche))) {
      addFunctionScoreQuery(body, updatedQuery);
    }

    // Ajout highlightFields
    addHighlightFields(body);

    // Pagination
    if (facet != null) {
      body.from(0);
      body.size(0);
    } else {
      int from = getFrom();
      int size = getSize();
      body.from(from);
      body.size(size);
    }

    SortOptions[] buildSort = fondConfiguration.buildSort(recherche.getSort());
    if (buildSort != null) {
      for (SortOptions sortBuilder : buildSort) {
        body.sort(sortBuilder);
      }
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if (StringUtils.isNotEmpty(recherche.getSort()) && StringUtils.isNotEmpty(
      recherche.getSecondSort())) {
      SortOptions[] buildSecondSort = fondConfiguration.buildSort(recherche.getSecondSort());
      if (buildSecondSort != null && buildSecondSort.length > 0) {
        //for (SortBuilder<?> sortBuilder : buildSecondSort) {
        body.sort(buildSecondSort[0]);
        //}
      }
    }

    Set<String> indices = fondConfiguration.getSearchIndices();
    sourceBuilder
      .header(h -> h
        .index(indices.stream().toList())
        .searchType(SearchType.DfsQueryThenFetch))
      .body(body.build());

    return sourceBuilder;
  }

  @Override
  public BoolQuery.Builder generateQuery() {
    assertBuilderComplete();
    return generateQuery(false);
  }

  protected BoolQuery.Builder generateQuery(boolean withRechercheFilters) {
    if (CollectionUtils.isNotEmpty(recherche.getFiltres())) {
      recherche.getFiltres().forEach(filtre -> {
        ChampDTO champ = fondConfiguration.getFilterBuilder().withFilter(filtre).addPreciseSearchFilters();
        if (champ != null) {
          recherche.getChamps().add(champ);
        }
      });
    }

    BoolQuery.Builder docQuery = fondConfiguration.getChampBuilder()
      .withChamps(recherche.getChamps()).withOperateur(recherche.getOperateur()).buildESRequest();
    if (CollectionUtils.isNotEmpty(fondConfiguration.getNestedConfigurations())) {
      docQuery = addNestedQuery(docQuery, withRechercheFilters);
    }
    addStandardFilters(docQuery);
    return docQuery;
  }

  @Override
  public Map<String, Map<ResultConfiguration, RequestItem.Builder>> generateSearchPartRequest(List<String> ids) {
    Map<String, Map<ResultConfiguration, RequestItem.Builder>> map = new HashMap<>();
    if (CollectionUtils.isEmpty(fondConfiguration.getResultsConfigurations())) {
      return map;
    }
    for (String id : ids) {
      Map<ResultConfiguration, RequestItem.Builder> requestMap = new HashMap<>();
      map.put(id, requestMap);
      for (ResultConfiguration resultConfiguration : fondConfiguration.getResultsConfigurations()) {
        RequestItem.Builder searchRequest = generateSearchPartRequest(resultConfiguration, id);
        if (searchRequest != null) {
          requestMap.put(resultConfiguration, searchRequest);
        }
      }
    }
    return map;
  }

  @Override
  public BoolQuery.Builder generateBoolQueryForNestedAggregation(
    NestedConfiguration nestedConfiguration) {
    Function<TargetType, Map<String, Float>> lambdaToGetFields = fondConfiguration.getFondFields()
      .getLambdaToGetFields(nestedConfiguration.getNestedField());
    BoolQuery.Builder query = new BoolQuery.Builder();
    addShouldQueryFromRecherche(lambdaToGetFields, query);

    return query;
  }

  protected void assertBuilderComplete() {
    if (recherche == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "fond");
    }
    if (fondConfiguration == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "fondConfiguration");
    }
  }

  protected int getSize() {
    return recherche.getPageSize() != null
      ? Ints.constrainToRange(recherche.getPageSize(), 0, 100)
      : 10;
  }

  protected int getFrom() {
    if (recherche.getPageNumber() == null) {
      return 0;
    }
    int fromIndice = recherche.getPageSize() > 1
      ? (recherche.getPageNumber() - 1) * recherche.getPageSize()
      : 0;
    return Ints.constrainToRange(fromIndice, 0, 10000);

  }

  protected void addStandardFilters(BoolQuery.Builder boolQuery) {
    fondConfiguration.getFilterBuilder().withSpecificSearchDto(this.recherche)
      .buildStandardFilters().forEach(boolQuery::filter);
  }

  protected void addFacetFilters(BoolQuery.Builder boolQuery, EnumFacet facet) {
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    List<FiltreDTO> filtres = recherche.getFiltres();
    if (CollectionUtils.isNotEmpty(filtres)) {
      if (facet != null) {
        filtres.stream()
          // Supprime le filtre sur la facette courante
          .filter(currentFilter -> !currentFilter.getFacette().equals(facet.toString()))
          .map(this::buildEsFilterRequest).filter(Predicates.notNull())
          .forEach(filterQueryBuilder::must);
      } else {
        filtres.stream().map(this::buildEsFilterRequest).filter(Predicates.notNull()).forEach(filterQueryBuilder::must);
      }
    }
    if (filterQueryBuilder.hasClauses()) {
      boolQuery.filter(filterQueryBuilder.build()._toQuery());
    }
  }

  protected void addHighlightFields(SearchRequest.Builder sourceBuilder) {
    if (CollectionUtils.isNotEmpty(fondConfiguration.getHighlightFields())) {
      Highlight.Builder highlightClause = HighlightClauseBuilder.buildHighlightClause(
        fondConfiguration.getHighlightFields(), recherche, fondConfiguration.getFondFields(), null);
      if (highlightClause != null) {
        sourceBuilder.highlight(highlightClause.build());
      }
    }
  }

  protected void addHighlightFields(MultisearchBody.Builder sourceBuilder) {
    if (CollectionUtils.isNotEmpty(fondConfiguration.getHighlightFields())) {
      Highlight.Builder highlightClause = HighlightClauseBuilder.buildHighlightClause(
        fondConfiguration.getHighlightFields(), recherche, fondConfiguration.getFondFields(), null);
      if(highlightClause != null) {
        sourceBuilder.highlight(highlightClause.build());
      }
    }
  }

  protected BoolQuery.Builder addNestedQuery(BoolQuery.Builder docQuery, boolean withRechercheFilters) {
    BoolQuery.Builder globalQuery = new BoolQuery.Builder();

    final boolean recherchesSurChampAll = !recherche.getChamps().stream()
      .filter(champ -> TargetType.ALL.equals(champ.getTypeChamp()))
      .toList().isEmpty();

    //[ALM-1914][Mantis-16186] remettre le code par defaut et mettre en commentaire les modifications de Rabii (voir partie en commentaire ci-dessous) car cela génére des regressions
    final boolean rechercheAvecOperateurOu = !Operateur.ET.equals(recherche.getOperateur());
    Consumer<? super Query> operation = (recherchesSurChampAll || rechercheAvecOperateurOu)
      ? query -> globalQuery.minimumShouldMatch("1").should(query)
      : globalQuery::must;

    if (docQuery.hasClauses()) {
      operation.accept(docQuery.build()._toQuery());
    }
    for (NestedConfiguration nestedConfiguration : fondConfiguration.getNestedConfigurations()) {
      final BoolQuery.Builder nestedBoolQueryBuilder = fondConfiguration.getChampBuilder()
        .withChamps(recherche.getChamps()).withOperateur(recherche.getOperateur())
        .withNestedConfiguration(nestedConfiguration).buildNestedESRequest();
      if (withRechercheFilters) {
        addFiltersForNested(nestedBoolQueryBuilder, nestedConfiguration);
      }

      if (nestedBoolQueryBuilder.hasClauses()) {
        BoolQuery query = nestedBoolQueryBuilder.build();
        final NestedQuery.Builder nestedQuery = new NestedQuery.Builder()
          .path(nestedConfiguration.getNestedField().getValue())
          .query(query._toQuery())
          .scoreMode(ChildScoreMode.Avg)
          .ignoreUnmapped(true);
        // 1. Les fonds qu'on souhaite sont : JORF, CODE, Texte consolidé.
        // 2. Dans le cas particulier on c'est une recherche "Tous les fonds",
        // on ne souhaite que les fonds du point 1
        if (fondConfiguration.getOrigines().contains(Fond.JORF.name()) ||
          fondConfiguration.getOrigines().contains(Fond.LEGI.name()) ||
          EsField.ARTICLES_ORIGINE.getEsFieldName().equals(fondConfiguration.getOriginesField())) {
          nestedQuery.scoreMode(ChildScoreMode.Max);
        }

        if (CollectionUtils.isNotEmpty(query.should()) || CollectionUtils.isNotEmpty(query.must())) {
          operation.accept(nestedQuery.build()._toQuery());
        } else {
          globalQuery.filter(nestedQuery.build()._toQuery());
        }
      }
    }
    return globalQuery;
  }

  protected void addFiltersForNested(BoolQuery.Builder query, NestedConfiguration nestedConfiguration) {
    List<ChampDTO> champs = new ArrayList<>();

    for(ChampDTO champDTO : recherche.getChamps()) {
      if (TargetType.ARTICLE.equals(champDTO.getTypeChamp())) {
        champs.add(champDTO);
      }
    }

    List<FiltreDTO> filtres = recherche.getFiltres();
    filtres.stream().map(currentFilter -> buildEsFilterRequest(currentFilter, champs, nestedConfiguration))
      .filter(Predicates.notNull()).forEach(query::filter);

  }

  protected Query buildEsFilterRequest(FiltreDTO filtre) {
    return fondConfiguration.getFilterBuilder().withFilter(filtre).buildESFilterRequest();
  }

  protected Query buildEsFilterRequest(FiltreDTO filtre, ResultConfiguration rc) {
    return fondConfiguration.getFilterBuilder().withFilter(filtre).buildESFilterRequest(rc);
  }

  protected Query buildEsFilterRequest(FiltreDTO filtre, List<ChampDTO> champs,
                                       NestedConfiguration nestedConfiguration) {
    return fondConfiguration.getFilterBuilder().withFilter(filtre, champs)
      .buildESNestedFilterRequest(nestedConfiguration);
  }

  protected RequestItem.Builder generateSearchPartRequest(ResultConfiguration rc, String id) {
    RequestItem.Builder sourceBuilder = new RequestItem.Builder();
    BoolQuery.Builder query = new BoolQuery.Builder();

    query.queryName(fondConfiguration.getClass().getName());

    if (CollectionUtils.isNotEmpty(rc.getHighlightFields())) {
      addCriteresToSecondaryQuery(query, rc);
      if (!query.hasClauses()) {
        return null;
      }
    }
    addIdSearchToSecondaryQuery(query, rc, id);
    addFilterSearchToSecondaryQuery(query, rc);

    MultisearchBody.Builder body = new MultisearchBody.Builder();

    //add must_not clause , for champ which have in there critere TypeRecherche = AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION
    addMustNotSearchToSecondaryQuery(query, rc);
    body.query(query.build()._toQuery());

    if (rc.getIncludeSourceField().isEmpty()) {
      body.source(sc -> sc.fetch(false));
    } else {
      body.source(sc -> sc.filter(sf -> sf
        .includes(rc.getIncludeSourceField().stream().map(EsField::getEsFieldName).toList())
      ));
    }

    Highlight.Builder highlightClause = HighlightClauseBuilder.buildHighlightClause(rc.getHighlightFields(), recherche,
      fondConfiguration.getFondFields(), rc);

    if (highlightClause != null) {
      body.highlight(highlightClause.build());
    }

    body.from(0);
    body.size(rc.getSize());
    Set<String> indices = rc.getIndices();

    sourceBuilder
      .header(h -> h
        .index(indices.stream().toList())
        .searchType(SearchType.DfsQueryThenFetch))
      .body(body.build());

    return sourceBuilder;
  }

  /**
   * a method that will filter champ, to retrieve only champ that have which have in there critere a
   * TypeRecherche AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION and will create queries that will be add
   * in the must_not clause
   *
   * @param query
   * @param rc
   */
  protected void addMustNotSearchToSecondaryQuery(BoolQuery.Builder query, ResultConfiguration rc) {

    Function<TargetType, Map<String, Float>> lambdaToGetFields = fondConfiguration.getFondFields()
      .getLambdaToGetFields(rc);

    // treatment to retrieve only champ which have in there critere a TypeRecherche
    // => AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION
    List<ChampDTO> champs = filterChampWithTypeRecherche(recherche.getChamps(),
      TypeRecherche.AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION);
    champs.addAll(filterChampWithTypeRecherche(recherche.getChamps(), TypeRecherche.AUCUN_DES_MOTS));

    if (!champs.isEmpty()) {

      // create the queries
      Set<Query> buildMustNotRequest = fondConfiguration.getChampBuilder().withChamps(champs)
        .buildSearchIdRequest(lambdaToGetFields);

      // fetch created queries and add them in the must_not clause of the query
      buildMustNotRequest.stream()
        .filter(Query::isBool)
        .map(request -> request.bool().mustNot())
        .flatMap(Collection::stream)
        .filter(Objects::nonNull)
        .forEach(query::mustNot);
    }

  }

  /**
   * a method that filter champ which have in there critere a corresponding TypeRecherche
   *
   * @param champs
   * @param typeRecherche
   * @return
   */
  private List<ChampDTO> filterChampWithTypeRecherche(List<ChampDTO> champs,
                                                      TypeRecherche typeRecherche) {

    return champs.stream().filter(champ -> {
      Optional<CritereDTO> findFirst = champ.getCriteres().stream()
        .filter(critere -> typeRecherche.equals(critere.getTypeRecherche())).findFirst();
      return findFirst.isPresent();
    }).collect(Collectors.toList());
  }

  protected void addIdSearchToSecondaryQuery(BoolQuery.Builder query, ResultConfiguration rc,
                                             String id) {
    TermQuery idQuery = TermQuery.of(tq -> tq.field(rc.getIdField().getEsFieldName()).value(id));
    query.must(idQuery._toQuery());
  }

  protected void addFilterSearchToSecondaryQuery(BoolQuery.Builder query, ResultConfiguration rc) {
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    List<FiltreDTO> filtres = recherche.getFiltres();
    if (CollectionUtils.isNotEmpty(filtres)) {
      filtres.stream().map(filtre -> this.buildEsFilterRequest(filtre, rc))
        .filter(Predicates.notNull()).forEach(filterQueryBuilder::must);
    }
    Map<EsField, List<String>> mustFilter = rc.getMustFilter();
    if (MapUtils.isNotEmpty(mustFilter)) {
      mustFilter.entrySet().stream()
        .map(entry -> TermsQuery.of(tq -> tq.field(entry.getKey()
          .getEsFieldName()).terms(tqf -> tqf
          .value(entry.getValue().stream().map(FieldValue::of).toList()))))
        .forEach(tq -> filterQueryBuilder.must(tq._toQuery()));
    }
    if (filterQueryBuilder.hasClauses()) {
      query.filter(filterQueryBuilder.build()._toQuery());
    }
  }

  protected void addCriteresToSecondaryQuery(BoolQuery.Builder query, ResultConfiguration rc) {
    Function<TargetType, Map<String, Float>> lambdaToGetFields = fondConfiguration.getFondFields()
      .getLambdaToGetFields(rc);
    addShouldQueryFromRecherche(lambdaToGetFields, query);
  }

  protected void addShouldQueryFromRecherche(
    Function<TargetType, Map<String, Float>> lambdaToGetFields, BoolQuery.Builder query) {
    Set<Query> buildSearchIdRequest = fondConfiguration.getChampBuilder()
      .withChamps(recherche.getChamps()).buildSearchIdRequest(lambdaToGetFields);
    buildSearchIdRequest.forEach(query::should);
    if (CollectionUtils.isNotEmpty(buildSearchIdRequest)) {
      query.minimumShouldMatch("1");
    }
  }

  @Override
  public RequestAndQueryBuilder setForAllFondsSearch() {
    forAllFondsSearch = true;
    return this;
  }

  protected MultisearchBody.Builder getMultiSearchBodyBuilderFromMSB(MultisearchBody oldBody) {
    return new MultisearchBody.Builder()
      .query(oldBody.query())
      .trackTotalHits(oldBody.trackTotalHits())
      .source(oldBody.source())
      .highlight(oldBody.highlight())
      .aggregations(oldBody.aggregations())
      .sort(oldBody.sort())
      .scriptFields(oldBody.scriptFields())
      .docvalueFields(oldBody.docvalueFields())
      .storedFields(oldBody.storedFields())
      .from(oldBody.from())
      .size(oldBody.size())
      ;
  }

}
