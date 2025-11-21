package fr.gouv.lf.search.builder.all;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SearchType;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultisearchBody;
import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import com.google.common.base.Predicates;
import com.google.common.primitives.Ints;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.RequestAndQueryBuilder;
import fr.gouv.lf.search.builder.highlight.HighlightClauseBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.ElasticResponseUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.core.type.filter.AssignableTypeFilter;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.stream.Collectors;

public class AllRequestAndQueryBuilder implements RequestAndQueryBuilder {

  private RechercheSpecifiqueDTO rechercheSpecifique;
  private Set<FondConfiguration> fondConfigurationSet;
  private final FondConfiguration allFondConfiguration;
  private SearchResponse<?> primaryResponse;

  public AllRequestAndQueryBuilder(FondConfiguration fondConfiguration) {
    allFondConfiguration = fondConfiguration;
  }

  @Override
  public SearchRequest.Builder generateSearchRequest() {
    assertBuilderIsReady(false);
    Set<FondConfiguration> fondConfigurationList = getListFondConfigurationWithAnnotation();
    filtreFondsRequetesSelonChoixFacetteAllFacet(fondConfigurationList);
    SearchRequest.Builder searchRequest = new SearchRequest.Builder();
    searchRequest.index(Arrays.asList(mergeFondsConfigurationsIndicesForIdRequest(fondConfigurationList)));
    searchRequest.searchType(SearchType.DfsQueryThenFetch);

    searchRequest.trackTotalHits(tth -> tth.enabled(true));
    BoolQuery.Builder query = generateQuery();

    addFacetFilters(query, null);

    if (!allFondConfiguration.getBoost(rechercheSpecifique).isEmpty()) {
      searchRequest.query(q -> q
        .functionScore(fsq -> fsq
          .query(query.build()._toQuery())
          .functions(allFondConfiguration.getBoost(rechercheSpecifique))
          .boostMode(FunctionBoostMode.Multiply)
        )
      );

    } else {
      searchRequest.query(query.build()._toQuery());
    }
    searchRequest.source(sc -> sc.fetch(false));
    allFondConfiguration.getAggregations().forEach(searchRequest::aggregations);

    int from = getFrom();
    int size = getSize();
    searchRequest.from(from);
    searchRequest.size(size);

    SortOptions[] buildSort = allFondConfiguration.buildSort(rechercheSpecifique.getSort());
    if (buildSort != null) {
      for (SortOptions sortBuilder : buildSort) {
        searchRequest.sort(sortBuilder);
      }
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if(StringUtils.isNotEmpty(rechercheSpecifique.getSort()) && StringUtils.isNotEmpty(rechercheSpecifique.getSecondSort())) {
      SortOptions[] buildSecondSort = allFondConfiguration.buildSort(rechercheSpecifique.getSecondSort());
      if (buildSecondSort != null && buildSecondSort.length > 0) {
        searchRequest.sort(buildSecondSort[0]);
      }
    }

    return searchRequest;
  }

  /**
   * <p>
   * Génère la requête tous les contenus qui permet de récupérer une liste d'identifiants de
   * documents correspondant aux critères fournis dans la recherche.
   * </p>
   * <p>
   * Cette requête est paramétrée pour utiliser les index avec nested.
   * </p>
   *
   * @return la requête à exécuter dans Elasticsearch
   */
  @Override
  public RequestItem.Builder generateSearchRequest(EnumFacet facet) {
    assertBuilderIsReady(false);
    Set<FondConfiguration> fondConfigurationList = getListFondConfigurationWithAnnotation();
    filtreFondsRequetesSelonChoixFacetteAllFacet(fondConfigurationList);

    MultisearchBody.Builder body = new MultisearchBody.Builder().trackTotalHits(tth -> tth.enabled(true));

    BoolQuery.Builder query = generateQuery();

    addFacetFilters(query, facet);

    if (!allFondConfiguration.getBoost(rechercheSpecifique).isEmpty()) {
      body.query(q -> q
        .functionScore(fsq -> fsq
          .query(query.build()._toQuery())
          .functions(allFondConfiguration.getBoost(rechercheSpecifique))
          .boostMode(FunctionBoostMode.Multiply)
        )
      );

    } else {
      body.query(query.build()._toQuery());
    }
    body.source(sc -> sc.fetch(false));
    allFondConfiguration.getAggregations().forEach(body::aggregations);

    if (facet != null) {
      body.from(0);
      body.size(0);
    } else {
      int from = getFrom();
      int size = getSize();
      body.from(from);
      body.size(size);
    }

    SortOptions[] buildSort = allFondConfiguration.buildSort(rechercheSpecifique.getSort());
    if (buildSort != null) {
      for (SortOptions sortBuilder : buildSort) {
        body.sort(sortBuilder);
      }
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if(StringUtils.isNotEmpty(rechercheSpecifique.getSort()) && StringUtils.isNotEmpty(rechercheSpecifique.getSecondSort())) {
      SortOptions[] buildSecondSort = allFondConfiguration.buildSort(rechercheSpecifique.getSecondSort());
      if (buildSecondSort != null && buildSecondSort.length > 0) {
        body.sort(buildSecondSort[0]);
      }
    }

    return new RequestItem.Builder()
      .header(h -> h
        .index(Arrays.asList(mergeFondsConfigurationsIndicesForIdRequest(fondConfigurationList)))
        .searchType(SearchType.DfsQueryThenFetch))
      .body(body.build());
  }

  /**
   * <p>
   * Génère la requête tous les contenus qui permet de récupérer pour une liste d'id de documents
   * fournis au builder, les champs et les extraits pertinents nécessaires à l'affichage.
   * </p>
   * <p>
   * Cette requête est paramétrée pour utiliser les versions d'index sans nested.
   * </p>
   *
   * @return la requête à exécuter dans Elasticsearch
   */
  public SearchRequest generateSearchRequestForGetFieldsAndHighlights() {
    assertBuilderIsReady(true);
    Set<FondConfiguration> fondConfigurationList = getListFondConfigurationWithAnnotation();
    filtreFondsRequetesSelonChoixFacetteAllFacet(fondConfigurationList);
    SearchRequest.Builder searchRequest = new SearchRequest.Builder();
    searchRequest.index(Arrays.asList(
      mergeFondsConfigurationsIndicesForGetFieldsAndHighlightRequest(fondConfigurationList)));
    searchRequest.searchType(SearchType.DfsQueryThenFetch);

    BoolQuery.Builder query = new BoolQuery.Builder().minimumShouldMatch("1");

    query.should(generateQueriesForGetFieldsAndHighlightRequest(primaryResponse.hits()));

    searchRequest.query(query.build()._toQuery());
    searchRequest.source(sc -> sc.fetch(false));
    allFondConfiguration.getStoredFields().forEach(searchRequest::storedFields);
    allFondConfiguration.getDocValueFields().forEach(value -> searchRequest.docvalueFields(faf -> faf.field(value)));

    searchRequest.from(0);
    searchRequest.size(primaryResponse.hits().hits().size());

    Highlight.Builder highlightBuilder = HighlightClauseBuilder.buildHighlightClause(
      allFondConfiguration.getHighlightFields(), rechercheSpecifique,
      allFondConfiguration.getFondFields(), null);

    if(highlightBuilder != null) {
      searchRequest.highlight(highlightBuilder.build());
    }
    return searchRequest.build();
  }

  @Override
  public RequestAndQueryBuilder withFond(RechercheSpecifiqueDTO rechercheSpecifique) {
    this.rechercheSpecifique = rechercheSpecifique;
    return this;
  }

  protected Query buildEsFilterRequest(FiltreDTO filtre) {
    return allFondConfiguration.getFilterBuilder().withFilter(filtre)
      .buildESFilterRequest();
  }

  protected void addFacetFilters(BoolQuery.Builder boolQuery, EnumFacet facet) {
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    List<FiltreDTO> filtres = rechercheSpecifique.getFiltres();
    if (CollectionUtils.isNotEmpty(filtres)) {
      if (facet != null) {
        filtres.stream()
          // Supprime le filtre sur la facette courante
          .filter(currentFilter -> !currentFilter.getFacette().equals(facet.toString()))
          .map(this::buildEsFilterRequest).filter(Predicates.notNull())
          .forEach(filterQueryBuilder::must);
      } else {
        filtres.stream().map(this::buildEsFilterRequest).filter(Predicates.notNull())
          .forEach(filterQueryBuilder::must);
      }
    }
    if (filterQueryBuilder.hasClauses()) {
      boolQuery.filter(filterQueryBuilder.build()._toQuery());
    }
  }

  @Override
  public BoolQuery.Builder generateQuery() {
    BoolQuery.Builder queryBuilder = new BoolQuery.Builder().minimumShouldMatch("1");
    Set<FondConfiguration> fondsConfigurations = getListFondConfigurationWithAnnotation();
    fondsConfigurations.forEach(fondConfiguration -> {
      RequestAndQueryBuilder requestAndQueryBuilder = fondConfiguration.getRequestAndQueryBuilder();
      final BoolQuery.Builder boolBuilder = requestAndQueryBuilder.withFond(rechercheSpecifique)
        .setForAllFondsSearch().generateQuery();
      boolBuilder.queryName(fondConfiguration.getClass().getName());
      boolBuilder.filter(TermsQuery.of(tq -> tq
          .field("_index")
          .terms(tqf -> tqf.value(
              getAllRequestIndexesFromFondConfiguration(fondConfiguration)
                .stream()
                .map(FieldValue::of)
                .toList()
            )
          )
        )._toQuery()
      );

      Optional<Query> mustNotQueryBuilder = fondConfiguration.getMustNotQueryForAllRequest();
      mustNotQueryBuilder.ifPresent(boolBuilder::mustNot);

      queryBuilder.should(boolBuilder.build()._toQuery());

    });

    return queryBuilder;
  }

  public Set<FondConfiguration> getListFondConfigurationWithAnnotation() {
    if (fondConfigurationSet != null) {
      return fondConfigurationSet;
    }
    ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
    scanner.addIncludeFilter(new AnnotationTypeFilter(IsFondConfiguration.class));
    scanner.addIncludeFilter(new AssignableTypeFilter(FondConfiguration.class));
    Set<FondConfiguration> fondsConfigurations = new HashSet<>();
    scanner.findCandidateComponents("fr.gouv.lf.search.fond").stream()
      .filter(bean -> !isExcludeInAllFondRequest(bean))
      .forEach(bean -> fondsConfigurations.add(instantiateFondConfiguration(bean)));
    this.fondConfigurationSet = fondsConfigurations;
    return fondConfigurationSet;
  }

  private boolean isExcludeInAllFondRequest(BeanDefinition bean) {
    try {
      return AnnotationUtils
        .findAnnotation(Class.forName(bean.getBeanClassName()), IsFondConfiguration.class)
        .excludeInAllFondRequest();
    } catch (ClassNotFoundException e) {
      throw EngineSearchException.createExceptionForInvalidFondConfiguration(bean.getBeanClassName(), e);
    }
  }

  private FondConfiguration instantiateFondConfiguration(BeanDefinition bean) {
    try {
      if (FondConfiguration.class.isAssignableFrom(Class.forName(bean.getBeanClassName()))) {
        return (FondConfiguration) Class.forName(bean.getBeanClassName()).getConstructor()
          .newInstance();
      }
    } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
             | IllegalArgumentException | InvocationTargetException | NoSuchMethodException
             | SecurityException e) {
      throw EngineSearchException.createExceptionForInvalidFondConfiguration(bean.getBeanClassName(), e);
    }
    throw EngineSearchException.createExceptionForInvalidConfigurationAnnotation(bean.getBeanClassName());
  }

  /**
   * Récupère la liste des index à utiliser pour la requête de recherche des identifiants de
   * documents.
   *
   * @param fondConfigurationList
   *           liste des fonds utilisés dans la requête
   * @return liste des index
   */
  private String[] mergeFondsConfigurationsIndicesForIdRequest(
    Set<FondConfiguration> fondConfigurationList) {
    Set<String> mergeIndices = new HashSet<>();
    fondConfigurationList.forEach(fondConfiguration -> mergeIndices.addAll(fondConfiguration.getSearchIndices()));
    return mergeIndices.toArray(new String[mergeIndices.size()]);
  }

  /**
   * <p>
   * Récupère la liste des index à utiliser pour la requête de récupération des champs et des
   * extraits pertinents des documents.
   * </p>
   * <p>
   * Pour chaque fond, si un index est défini dans l'annotation {@link IsFondConfiguration} alors
   * ce sera cet index qui sera utilisé, sinon ce sera celui par défaut dans la configuration du
   * fond
   * </p>
   *
   * @param fondConfigurationList
   *           liste des fonds utilisés dans la requête
   * @return liste des index
   */
  private String[] mergeFondsConfigurationsIndicesForGetFieldsAndHighlightRequest(
    Set<FondConfiguration> fondConfigurationList) {
    Set<String> mergeIndices = new HashSet<>();
    fondConfigurationList.forEach(fondConfiguration -> {
      EsIndexEnum[] specificIndices = AnnotationUtils
        .findAnnotation(fondConfiguration.getClass(), IsFondConfiguration.class)
        .allFondRequestGetDocumentsFieldsAndHighlightIndices();
      if (ArrayUtils.isNotEmpty(specificIndices)) {
        for (EsIndexEnum esIndexEnum : specificIndices) {
          mergeIndices.add(esIndexEnum.getName());
        }
      } else {
        mergeIndices.addAll(fondConfiguration.getSearchIndices());
      }
    });
    return mergeIndices.toArray(new String[mergeIndices.size()]);
  }

  /**
   * <b>Récupère la liste de tous les types de documents possibles pour la recherche.</b>
   * <p>
   * Inclut à la fois les types de documents de la recherche des identifiants de documents et de la
   * recherche des champs et des extraits pertinents.
   * </p>
   *
   * @param fondConfiguration
   * @return
   */
  private Set<String> getAllRequestIndexesFromFondConfiguration(
    FondConfiguration fondConfiguration) {
    Set<String> typesSet = new HashSet<>();
    typesSet.addAll(fondConfiguration.getIndices());
    typesSet.addAll(getSpecialIndexesForGetFieldsAndHighlightRequest(fondConfiguration));
    return typesSet;
  }

  /**
   * <p>
   * Pour une configuration de fond, récupère les types de documents à utiliser pour la requête de
   * récupération des champs et des extraits pertinents.
   * </p>
   * <p>
   * En priorité on recherche les types dans l'annotation {@link IsFondConfiguration}, si rien
   * n'est défini, on récupère ceux par défaut dans la configuration du fond.
   * </p>
   *
   * @param fondConfiguration
   *           le fond dans lequel rechercher les types de documents
   * @return la liste des types de documents
   */
  private Set<String> getSpecialIndexesForGetFieldsAndHighlightRequest(FondConfiguration fondConfiguration) {
    IsFondConfiguration annotation = AnnotationUtils.findAnnotation(fondConfiguration.getClass(), IsFondConfiguration.class);
    if (annotation != null) {
      EsIndexEnum[] specificTypes = annotation.allFondRequestGetDocumentsFieldsAndHighlightTypes();
      if (ArrayUtils.isNotEmpty(specificTypes)) {
        Set<String> indexesSet = new HashSet<>();
        for (EsIndexEnum esIndexEnum : specificTypes) {
          indexesSet.add(esIndexEnum.name().toLowerCase());
        }
        return indexesSet;
      } else {
        return fondConfiguration.getIndices();
      }
    } else {
      return fondConfiguration.getIndices();
    }
  }

  protected int getSize() {
    return rechercheSpecifique.getPageSize() != null
      ? Ints.constrainToRange(rechercheSpecifique.getPageSize(), 0, 100)
      : 10;
  }

  protected int getFrom() {
    if (rechercheSpecifique.getPageNumber() == null) {
      return 0;
    }
    int fromIndice = rechercheSpecifique.getPageSize() > 1
      ? (rechercheSpecifique.getPageNumber() - 1) * rechercheSpecifique.getPageSize()
      : 0;
    return Ints.constrainToRange(fromIndice, 0, 10000);
  }

  @Override
  public Map<String, Map<ResultConfiguration, RequestItem.Builder>> generateSearchPartRequest(List<String> ids) {
    throw new UnsupportedOperationException();
  }

  @Override
  public BoolQuery.Builder generateBoolQueryForNestedAggregation(
    NestedConfiguration nestedConfiguration) {
    throw new UnsupportedOperationException();
  }

  /**
   * Filtre la liste des fonds à requêter si des fonds sont cochés dans la facette FOND
   *
   * @param fondConfigurations
   */
  private void filtreFondsRequetesSelonChoixFacetteAllFacet(
    Set<FondConfiguration> fondConfigurations) {
    // Recherche dans les filtres, le filtre concernant la facette FOND
    final Optional<FiltreDTO> filtreFonds = rechercheSpecifique.getFiltres().stream()
      .filter(filtre -> AllFacet.FOND.toString().equals(filtre.getFacette())).findFirst();
    if (filtreFonds.isPresent() && CollectionUtils.isNotEmpty(filtreFonds.get().getValeurs())) {
      // Récupère la liste des Fonds cochés depuis la liste des valeurs passées dans la requête
      final List<Fond> fondsCoches = filtreFonds.get().getValeurs().stream()
        .map(Fond::getEnumFromString).collect(Collectors.toList());
      fondConfigurations
        .removeIf(filter -> !isFondConfigurationCocheDansLaFacette(filter, fondsCoches));
    }
  }

  /**
   * Teste si le fond a été coché ou pas dans la facette FOND
   *
   * @param fondConfiguration
   *           le fond à tester
   * @param fondCoches
   *           la liste des fonds cochés
   * @return un flag indiquant si le fond fait partie des fonds cochés
   */
  private boolean isFondConfigurationCocheDansLaFacette(FondConfiguration fondConfiguration,
                                                        List<Fond> fondCoches) {
    List<Fond> fonds = getCodesDuFondDansFacetteAllFacet(fondConfiguration);
    return CollectionUtils.containsAny(fonds, fondCoches);
  }

  /**
   * Récupère la liste des codes de fond paramétrés pour ce fond dans l'annotation
   * {@link IsFondConfiguration}
   *
   * @param fondConfiguration
   *           le fond pour lequel lire l'annotation
   * @return la liste des fonds configurés
   */
  private List<Fond> getCodesDuFondDansFacetteAllFacet(FondConfiguration fondConfiguration) {
    Fond[] fondsConfigures = AnnotationUtils
      .findAnnotation(fondConfiguration.getClass(), IsFondConfiguration.class)
      .codesDuFondDansFacetteAllFacet();
    return Arrays.asList(fondsConfigures);
  }

  @Override
  public RequestAndQueryBuilder setForAllFondsSearch() {
    // Rien de spécial ici, nous sommes dans le builder de la requête sur tous les fonds
    return this;
  }

  /**
   * Fournit le résultat de la requête de recherche des identifiants de documents Nous utiliserons
   * ce résultat pour filtrer la récupération des extraits pertinents et des champs nécessaires
   * pour les textes.
   *
   * @param primaryResponse
   *           réponse elasticsearch contenant les identifiants de documents répondant à la
   *           recherche
   * @return retourne ce builder
   */
  public AllRequestAndQueryBuilder withPrimaryResponse(SearchResponse<?> primaryResponse) {
    this.primaryResponse = primaryResponse;
    return this;
  }

  /**
   * <b>Teste si tous les paramètres indispensables sont fournis</b>
   *
   * @param forRequestGetFieldAndHighlight
   *           Si le paramètre est à false, alors on teste pour la requête de récupération des
   *           identifiants de documents ; sinon pour la requête de récupération des champs et des
   *           extraits pertinents.
   * @throws EngineSearchException
   *            dans le cas où les paramètres sont incompatibles avec la requête demandée
   */
  private void assertBuilderIsReady(boolean forRequestGetFieldAndHighlight) {
    if (rechercheSpecifique == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "rechercheSpecifique");
    }
    if (allFondConfiguration == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "allFondConfiguration");
    }
    if (forRequestGetFieldAndHighlight && (primaryResponse == null || primaryResponse.hits().total().value() < 1)) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(), "primaryResponse");
    }
  }

  /**
   * <b>Génère les requêtes should à utiliser pour récupérer les informations des textes</b>
   * <p>
   * Les requêtes générées seront des requêtes should. Les hits sont ordonnés tout d'abords par
   * fond. Ensuite pour chaque fond on génère une requête should qui contiendra une requête
   * TermQuery par hit du fond. Chaque TermQuery sera boosté avec le score que le hit a obtenu dans
   * la requête de récupération des id afin de conserver l'ordre des résultats.
   * </p>
   *
   * @param hits
   *           les hits reçus dans la réponse de la requête de recherche des id de documents
   * @return liste des requêtes should générées
   */
  private List<Query> generateQueriesForGetFieldsAndHighlightRequest(HitsMetadata<?> hits) {
    Map<String, List<Hit<?>>> hitsToFondAssociationMap = new HashMap<>();
    hits.hits().forEach(hit -> completeHitsToFondAssocationMap(hit, hitsToFondAssociationMap));
    return hitsToFondAssociationMap.entrySet().stream()
      .map(e -> createShouldQueryGorGetFieldsAndHighlightRequest(e.getKey(), e.getValue()))
      .collect(Collectors.toList());
  }

  /**
   * Permet d'assoricer un hit au fond duquel il est issu et complète la map d'association
   *
   * @param hit
   *           le hit à associer
   * @param map
   *           la map contenant les associations des hits par fond
   */
  private void completeHitsToFondAssocationMap(Hit<?> hit, Map<String, List<Hit<?>>> map) {
    String nomClassConfiguration = ElasticResponseUtil.extractFirstMatchedQueryName(hit);
    map.computeIfAbsent(nomClassConfiguration, k -> new ArrayList<>()).add(hit);
  }

  /**
   * Permet de créer une requête booléenne should pour un fond avec une term query par hit
   *
   * @param fond
   * @param hits
   * @return
   */
  private Query createShouldQueryGorGetFieldsAndHighlightRequest(String fond,
                                                                 List<Hit<?>> hits) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder().queryName(fond);
    hits.forEach(hit -> boolQuery.should(createTermQueryForDocumentHit(hit)));
    return boolQuery.build()._toQuery();
  }

  /**
   * <b>Crée une term query elasticsearch depuis un hit d'une précédente requête</b>
   * <p>
   * La term query sera faite par _id du document. Le boost sera initialisé avec la valeur du score
   * du hit fournit pour conserver l'ordre des résultats.
   * </p>
   *
   * @param hit
   *           le hit provenant de la réponse de la requête de recherche des identifiants de
   *           documents
   * @return la term query qui peut être ajoutée dans le should de la requête de récupération des
   *         champs et extraits pertinents
   */
  private Query createTermQueryForDocumentHit(Hit<?> hit) {
    return TermQuery.of(tq -> tq.field(EsField._ID.getEsFieldName()).value(hit.id()).boost(hit.score().floatValue()))._toQuery();
  }
}
