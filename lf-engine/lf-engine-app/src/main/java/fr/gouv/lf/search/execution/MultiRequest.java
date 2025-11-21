package fr.gouv.lf.search.execution;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.MsearchRequest;
import co.elastic.clients.elasticsearch.core.MsearchResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.msearch.MultisearchBody;
import co.elastic.clients.elasticsearch.core.msearch.MultisearchHeader;
import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.PlanDeClassement;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchAdditionalResult;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.ISearchFactory;
import fr.gouv.lf.engine.factory.search.SearchAllFactory;
import fr.gouv.lf.engine.factory.search.legi.CodeLegalStatusFactory;
import fr.gouv.lf.engine.factory.search.legi.CodeReleaseDateFactory;
import fr.gouv.lf.engine.factory.search.legi.LawDecreeLegalStatusFactory;
import fr.gouv.lf.engine.factory.search.legi.LawDecreeReleaseDateFactory;
import fr.gouv.lf.engine.factory.search.tab.*;
import fr.gouv.lf.search.factory.SearchRequestFactory;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.ElasticResponseUtil;
import fr.gouv.lf.search.util.StringOperationsUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.Map.Entry;
import java.util.function.Consumer;

public class MultiRequest {

  private static final int MAXIMUM_RETRIES = 3;
  private static final int RETRY_DELAY_MS = 100;
  private static final Logger logger = LoggerFactory.getLogger(MultiRequest.class);

  private final SearchRequestDTO request;
  private SearchRequest primaryRequest;
  private SearchResponse<?> primaryResponse;
  private SearchResponse<?> allFondGetFieldAndHighlightResponse;
  private Map<String, Map<ResultConfiguration, RequestItem.Builder>> secondaryRequests;
  private Map<FondConfiguration, SearchRequest> joinedRequests;
  private Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses;
  private Map<FondConfiguration, MultiSearchItem<?>> joinedResponses;
  private ElasticsearchClient client;
  private Map<EnumFacet, RequestItem> facetRequests;
  private Map<EnumFacet, MultiSearchItem<?>> facetResponses;
  private SearchResponseDTO transformedResponses;

  public MultiRequest(SearchRequestDTO request) {
    this.request = request;
  }

  /**
   * Ici sont exécutés toutes les étapes de la multi-requêtes :
   *
   * <ul>
   * <li>Génération de la requête primaire</li>
   * <li>Exécution de la requête primaire</li>
   * <li>Récupérations des ids de textes et configuration de recherche par type de document dans la
   * requête primaire</li>
   * <li>Génération des requêtes secondaires</li>
   * <li>Exécution des requêtes secondaires</li>
   * <li>Génération des requêtes des facettes</li>
   * <li>Exécution des requêtes des facettes</li>
   * <li>Génération des requêtes jointes</li>
   * <li>Exécution des requêtes jointes</li>
   * <li>Transformation de l'ensemble des résultats en {@link SearchResponseDTO} telle qu'attendue
   * par le front web.</li>
   * </ul>
   *
   * Si une {@link IOException} est rencontrée lors de l'exécution d'une requête, celle-ci sera
   * rejouée après un délai de 100ms, pour éventuellement pallier à un souci ponctuel de
   * communication avec le cluster ES.
   *
   * @param client
   *           Le {@link ElasticsearchClient} à utiliser pour l'exécution des requêtes
   * @throws IllegalStateException
   *            lorsqu'un souci survient avec le client ES. Il est conseillé d'instancier un
   *            nouveau {@link ElasticsearchClient} et de l'utiliser dans une nouvelle
   *            {@link MultiRequest}
   */
  public void execute(ElasticsearchClient client) throws IllegalStateException {
    this.client = client;
    //la méthode transformRequest va vérifier si on fait une recherche simple avec une valeur composée de terms normaux et recherche exacte exemple : L. 111-1 "code du service national"
    //elle va modifier des critères dans la request
    transformRequest(request);
    primaryRequest = SearchRequestFactory.createSearchRequestFromRecherche(request).build();
    // TODO handle errors

    logger.debug("Exécution de la primaryRequest");
    primaryResponse = performRequest(primaryRequest);
    // Cas particulier pour ALL où l'on veut pouvoir utiliser plusieurs
    // configuration différentes
    if (request.getFond().equals(FondRecherche.ALL)) {
      executeRequetesTousLesContenus();
    } else {
      List<String> ids = new ArrayList<>();
      primaryResponse.hits().hits().forEach(h -> ids.add(h.id()));
      secondaryRequests = SearchRequestFactory.getResultsRequestsSimpleFond(request, ids);
    }
    logger.debug("Exécution des secondaryRequests");
    secondaryResponses = performSecondaryRequests();
    facetRequests = SearchRequestFactory.createFacetSearchRequests(request);
    facetResponses = performFacetRequests();
    if (request.getFond().equals(FondRecherche.ALL)) {
      transformedResponses = mergeResponseWithFacets(primaryResponse,
        allFondGetFieldAndHighlightResponse, secondaryResponses, facetResponses);
      if (!transformedResponses.getResults().isEmpty() && !request.getRecherche().getChamps().isEmpty() &&
        !request.getRecherche().getChamps().getFirst().getTypeChamp().equals(TargetType.ALL)) {
        transformedResponses.getResults().getFirst().setDescriptionFusionHtml(null);
      }

    } else {
      if(request.getCachedData()!=null && !request.getCachedData().isEmpty()) {
        transformedResponses = mergeResponseWithFacets(primaryResponse, secondaryResponses,
          facetResponses, getTransformFactoryFromFond(request.getFond()), request.getCachedData());
      }else {
        transformedResponses = mergeResponseWithFacets(primaryResponse, secondaryResponses,
          facetResponses, getTransformFactoryFromFond(request.getFond()));
      }
    }

    if (request.getFond().equals(FondRecherche.ALL)) {
      buildAllJoinedRequest(transformedResponses);
    }
    else {
      joinedRequests = SearchRequestFactory.getResultsJoinedRequestsSimpleFond(request, transformedResponses);
    }

    if (!joinedRequests.isEmpty()) {
      logger.debug("Exécution des joinedRequests");
      joinedResponses = performJoinedRequests();
      transformedResponses = mergeResponseWithJoinedResponse(transformedResponses);
    }
  }

  /** Méthode permettant de modifier et d'ajouter des critères dans le cas où on fait une recherche combinée normale et exacte , exemple : L. 111-1 "code du service national"
   *  cette méthode a été rajoutée pour répondre au besoin de recherche avec troncature(ou sans) sur les numéros d'article, en forçant l'analyseur au niveau de la query si on a un seul champ
   *  keyword on a une exception.
   *  Afin d'éviter cela, on analyse la valeur du critère d'entrée (en recherche simple on a 1 champ avec 1 critère) si elle comporte une recherche exacte alors on modifie le critère courrant en supprimant
   *  la recherche exacte et on crée un nouveau critère qui la comporte.
   *
   * @param searchRequest
   */
  private void transformRequest(SearchRequestDTO searchRequest) {
    //On applique cette méthode que lorsqu'il s'agit d'une recherche simple
    //Une recherche simple comporte 1 champ et 1 critère pas plus
    List<ChampDTO> champs = searchRequest.getRecherche().getChamps();
    // on check la size des champs , si on a 1 champ ça veut dire qu'on est probablement en recherche simple
    if(champs != null && champs.size() == 1) {
      //check la size des critères
      List<CritereDTO> criteres = champs.getFirst().getCriteres();
      if(criteres.size()==1) {
        // check la proximity si on a la proximité ça veut dire qu'on est en recherche avancée et on ne split pas le critère et on ne force pas l'analyseurs
        if(criteres.getFirst().getProximite()!= null) {
          return;
        }
        //check la valeur du critère pour voir si elle contient des doubles quotes(recherche exacte)
        String valeur = criteres.getFirst().getValeur();
        //si ce critère comporte des doubles quotes alors on génère un autre critère et on modifie le courant
        if(StringOperationsUtils.containsDoubleQuotes(valeur)) {
          //on extrait les valeurs exactes
          List<String> extractExactSearchValue = StringOperationsUtils.extractExactSearchValue(valeur);
          //on nettoie la valeur des valeurs exactes
          String valueWithoutExactSearch = StringOperationsUtils.deleteExactSearchValueFromString(valeur);
          //on modifie le critère courant avec la valeur nettoyé des valeurs exactes
          modifyCritere(valueWithoutExactSearch,criteres);
          //on crée autant de critère qu'on a de valeurs exactes dans la liste
          createCritere(extractExactSearchValue,criteres);
        }
      }
    }
  }


  /** Méthode permettant de créer un nouveau critère avec recherche exacte et le rajoute à liste des critères de la recherche méthode
   *  Méthode faite pour la méthode transformRequest
   * @param extractExactSearchValue : Texte à rechercher en exact match
   * @param criteres : Critères de recherche
   */
  private void createCritere(List<String> extractExactSearchValue, List<CritereDTO> criteres) {

    List<CritereDTO> exactCriteres = extractExactSearchValue.stream()
      .filter(StringUtils::isNotBlank)
      .map(valeur -> {
        CritereDTO critere = new CritereDTO();
        critere.setValeur(valeur);
        critere.setOperateur(Operateur.ET);
        critere.setTypeRecherche(TypeRecherche.EXACTE);
        return critere;
      }).toList();

    criteres.addAll(exactCriteres);
  }

  /** Méthode permettant de modifier l'unique critère de la recherche simple par la nouvelle valeur sans les recherches exactes
   * @param valueWithoutExactSearch : Texte à rechercher sans exact match
   * @param criteres : Critères de recherche
   */
  private void modifyCritere(String valueWithoutExactSearch, List<CritereDTO> criteres) {
    CritereDTO critereDTO = criteres.getFirst();
    critereDTO.setValeur(valueWithoutExactSearch);
  }


  /**
   * <b>Méthode permettant d'exécuter les requêtes d'une recherche tous les contenus</b>
   * <p>
   * Une recherche dans tous les contenus est faite en plusieurs temps :
   * <ol>
   * <li>Une première requête est faite pour récupérer les id de documents, cette requête est faite
   * en interrogeant les index possédant des nested, on ne récupère que les id, cette requête est
   * faite en amont avec primaryRequest, la réponse est dans {@code primaryResponse}</li>
   * <li>Une deuxième requête est faite pour récupérer les champs et faire le highlight, cette
   * requête est faite sur des index sans nested, la réponse est dans
   * {@code allFondGetFieldAndHighlightResponse}</li>
   * <li>Ensuite des requêtes sont générées pour récupérer les champs et highlight des articles
   * dans l'index dédié aux articles afin d'éviter l'appel à des nested</li>
   * </ol>
   * </p>
   */
  private void executeRequetesTousLesContenus() {
    secondaryRequests = new HashMap<>();
    if (primaryResponse.hits().total().value() > 0) {
      Set<String> identifiantsDocuments = new HashSet<>();
      primaryResponse.hits().hits().forEach(hit -> identifiantsDocuments.add(hit.id()));
      allFondGetFieldAndHighlightResponse = performRequest(SearchRequestFactory
        .createGetFieldAndHighlightRequestForAllFondRecherche(request, primaryResponse));
      for (Entry<FondConfiguration, List<String>> entry : mapConfigurationToIdsAll().entrySet()) {
        Map<String, Map<ResultConfiguration, RequestItem.Builder>> resultsRequests = SearchRequestFactory
          .getResultsRequestsAll(entry.getKey(), entry.getValue(), request);
        secondaryRequests.putAll(resultsRequests);
      }
    }
  }

  /**
   * Construit la liste de toutes les requêtes jointes
   * @param transformedResponses
   */
  private void buildAllJoinedRequest(SearchResponseDTO transformedResponses) {
    joinedRequests = new HashMap<>();
    for (Entry<FondConfiguration, List<String>> entry : mapConfigurationToIdsAll().entrySet()) {
      Optional<SearchRequest>joinedRequest = SearchRequestFactory.createJoinedRequest(entry.getKey(),transformedResponses);
      joinedRequest.ifPresent(searchRequest -> joinedRequests.put(entry.getKey(), searchRequest));
    }
  }

  private MsearchResponse<?> performRequest(MsearchRequest request) {
    if (logger.isDebugEnabled()) {
      logger.debug("Requêtes exécutées: ");
      request.searches().forEach(r -> logger.debug(r.toString()));
    }
    return performRequest(request, 0);
  }

  private MsearchResponse<?> performRequest(MsearchRequest request, int currentTry) {
    MsearchResponse<?> response;
    try {
      response = client.msearch(request, Object.class);
    } catch (IOException e) {
      logger.error("Problème lors de l'exécution de la recherche. Essai " + currentTry, e);
      if (currentTry < MAXIMUM_RETRIES) {
        // Récursion sur MAXIMUM_RETRIES après RETRY_DELAY_MS
        sleep();
        response = performRequest(request, currentTry + 1);
      } else {
        throw new TechnicalException("Un problème de connexion est survenu lors de la recherche.", e);
      }
    }
    return response;
  }

  private SearchResponse<?> performRequest(SearchRequest currentRequest) {
    if (logger.isDebugEnabled()) {
      logger.debug("Requête exécutée vers les indexs {} : {}", currentRequest.index(), currentRequest.source());
    }
    return performRequest(currentRequest, 0);
  }

  private SearchResponse<?> performRequest(SearchRequest currentRequest, int currentTry) {
    SearchResponse<?> response;
    try {
      response = client.search(currentRequest, Object.class);
    } catch (IOException e) {
      logger.error("Problème lors de l'exécution de la recherche. Essai " + currentTry, e);
      if (currentTry < MAXIMUM_RETRIES) {
        // Récursion sur MAXIMUM_RETRIES après RETRY_DELAY_MS
        sleep();
        response = performRequest(currentRequest, currentTry + 1);
      } else {
        throw new TechnicalException("Un problème de connexion est survenu lors de la recherche.", e);
      }
    }
    return response;
  }

  private void sleep() {
    try {
      Thread.sleep(RETRY_DELAY_MS);
    } catch (InterruptedException e1) {

    }
  }

  /**
   * Associe un FondConfiguration à une liste d'ids de documents
   */
  private Map<FondConfiguration, List<String>> mapConfigurationToIdsAll() {
    Map<String, FondConfiguration> configurationClassNameToInstance = new HashMap<>();
    Map<FondConfiguration, List<String>> configToIds = new HashMap<>();
    for (Hit<?> hit : primaryResponse.hits().hits()) {
      if (CollectionUtils.isEmpty(hit.matchedQueries())) {
        throw new TechnicalException(String.format(
          "Le résultat de requête ne contient pas le nom de sa configuration : %s",
          hit.id()));
      }
      String configurationClassName = hit.matchedQueries().getFirst();
      FondConfiguration fondConfiguration = configurationClassNameToInstance.computeIfAbsent(
        configurationClassName, f -> getConfigurationForIndexAll(configurationClassName));
      List<String> mappedHits = configToIds.computeIfAbsent(fondConfiguration, f -> new ArrayList<>());
      mappedHits.add(hit.id());
    }
    return configToIds;
  }

  /**
   * Instancie un {@link FondConfiguration} en fonction du nom de class fournit
   *
   * @param configurationClassName
   *           Nom de classe récupéré dans le résultat elasticsearch
   * @return L'instance de configuration
   */
  private FondConfiguration getConfigurationForIndexAll(String configurationClassName) {
    try {
      final Class<?> configurationClass = Class.forName(configurationClassName);
      if (!FondConfiguration.class.isAssignableFrom(configurationClass)) {
        throw new TechnicalException(String.format("%s n'est pas une configuration de fond", configurationClassName));
      }
      return (FondConfiguration) configurationClass.getConstructor().newInstance();
    } catch (ClassNotFoundException e) {
      throw new TechnicalException(String.format("Configuration non reconnu: %s", configurationClassName));
    } catch (InstantiationException | IllegalAccessException | IllegalArgumentException
             | InvocationTargetException | NoSuchMethodException | SecurityException e) {
      throw new TechnicalException(String.format("Impossible d'instancier la configuration: %s", configurationClassName));
    }
  }


  private Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> performSecondaryRequests() {
    // Objet de réponse
    Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses = new HashMap<>();

    // Liste de lambdas qui placeront les résultats de la MultiSearchRequest aux
    // bons endroits dans la map de map de résultats
    List<Consumer<MsearchResponse<?>>> responseConsumers = new ArrayList<>();

    MsearchRequest.Builder multiRequest = null;

    if (!secondaryRequests.isEmpty()) {
      // Initialisation de la requête msearch
      multiRequest = new MsearchRequest.Builder();

      // Ajout des SearchRequest dans la MultiSearchRequest, et création des lambdas
      // de récupération
      // de résultat
      int requestIndex = 0;
      for (String documentId : secondaryRequests.keySet()) {
        // On crée dans la map de résultats la sous-map pour recevoir les résultats de la requête
        HashMap<ResultConfiguration, MultiSearchItem<?>> resultsForAGivenKey = new HashMap<>();
        responses.put(documentId, resultsForAGivenKey);

        List<RequestItem> searches = new ArrayList<>();
        for (Entry<ResultConfiguration, RequestItem.Builder> configToRequest : secondaryRequests.get(documentId).entrySet()) {

          RequestItem requestItem = configToRequest.getValue().build();

          ResultConfiguration searchConfig = configToRequest.getKey();

          // Ajoute la SearchRequest courante à la MultiSearchRequest
          searches.add(requestItem);

          // Crée une lambda qui récupèrera les résultats de la requête courante dans la
          // multiResponse et la placera dans le bon slot de l'objet de résultat
          final int currentRequestIndex = requestIndex++;
          responseConsumers.add(multiResponse -> resultsForAGivenKey.put(
              searchConfig, multiResponse.responses().get(currentRequestIndex).result()
            )
          );
        }

        multiRequest.searches(searches);
      }
    }

    if (multiRequest != null) {
      MsearchRequest mRequest = multiRequest.build();
      if (!mRequest.searches().isEmpty()) {
        // Exécution des requetes
        MsearchResponse<?> multiResponse = performRequest(mRequest);

        // Exécution des lambdas de récupération de résultat
        responseConsumers.forEach(c -> c.accept(multiResponse));
      }
    }
    return responses;
  }

  /**
   * Crée et exécute les requêtes jointes en utilisant une {@link MsearchRequest}
   */
  private Map<FondConfiguration, MultiSearchItem<?>> performJoinedRequests() {

    Map<FondConfiguration, MultiSearchItem<?>> responses = new HashMap<>();

    // Initialisation de la requête multisearch
    MsearchRequest.Builder multiRequest = new MsearchRequest.Builder();

    List<FondConfiguration> configurations = new ArrayList<>(joinedRequests.keySet());

    // Ajoute dans l'ordre les requêtes dans une MultiSearchRequest
    configurations.forEach(conf -> multiRequest
      .searches(
        RequestItem.of(builder -> builder
          .header(MultisearchHeader.of(h -> h))
          .body(MultisearchBody.of(b -> b
              .query(joinedRequests.get(conf).query())
              .source(joinedRequests.get(conf).source())
            )
          )
        )
      )
    );

    MsearchRequest mRequest = multiRequest.build();
    if (!mRequest.searches().isEmpty()) {
      // Exécution des requetes
      MsearchResponse<?> multiResponse = performRequest(mRequest);
      for (int i = 0; i < configurations.size(); ++i) {
        responses.put(configurations.get(i), multiResponse.responses().get(i).result());
      }
    }
    return responses;
  }


  /**
   * Crée et exécute les requêtes de facettes en utilisant une {@link MsearchRequest}
   */
  private Map<EnumFacet, MultiSearchItem<?>> performFacetRequests() {
    // Crée une liste ordonnée des facettes
    List<EnumFacet> orderedFacets = new ArrayList<>(facetRequests.keySet());
    MsearchRequest.Builder mSearchRequestBuilder = new MsearchRequest.Builder();

    // Ajoute dans l'ordre les requêtes dans une MultiSearchRequest
    orderedFacets.forEach(facet -> mSearchRequestBuilder.searches(facetRequests.get(facet)));

    // Génère la map de résultat
    Map<EnumFacet, MultiSearchItem<?>> responses = new HashMap<>();
    MsearchRequest mRequest = mSearchRequestBuilder.build();
    if (!mRequest.searches().isEmpty()) {
      MsearchResponse<?> multiResponse = performRequest(mRequest);
      for (int i = 0; i < orderedFacets.size(); ++i) {
        responses.put(orderedFacets.get(i), multiResponse.responses().get(i).result());
      }
    }

    return responses;
  }

  private SearchResponseDTO mergeResponseWithJoinedResponse(SearchResponseDTO transformedResponses) {
    List<SearchResult> results = transformedResponses.getResults();
    for (FondConfiguration conf : joinedResponses.keySet()) {
      MultiSearchItem<?> response = joinedResponses.get(conf);
      for (Hit<?> hit : response.hits().hits()) {
        Optional<SearchAdditionalResult> result = conf.transformResult(hit);
        if (result.isPresent()) {
          Optional<SearchResult> searchResult=getSearchResult(results, result.get().getId());
          searchResult.ifPresent(value -> value.getAdditionalResult()
            .put(conf.getClass().getSimpleName(), result.get()));
        }
      }
    }
    return transformedResponses;
  }

  private Optional<SearchResult> getSearchResult(List<SearchResult> results,String id) {
    for (SearchResult searchResult : results) {
      if (searchResult.getTitles().getFirst().getCid() != null && searchResult.getTitles().getFirst().getCid().equals(id)) {
        return Optional.of(searchResult);
      }
    }
    return Optional.empty();
  }

  private SearchResponseDTO mergeResponseWithFacets(SearchResponse<?> firstResponse,
                                                    Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses,
                                                    Map<EnumFacet, MultiSearchItem<?>> facetResponses,
                                                    ISearchFactory<SearchResult, SearchResponseDTO> transformFactory) {

    SearchResponseDTO transformedResponse = transformFactory.transform(firstResponse, responses, firstResponse.hits().total().value());
    return mergeTransformedResponseWithFacets(facetResponses, transformFactory, transformedResponse);
  }

  private SearchResponseDTO mergeResponseWithFacets(SearchResponse<?> firstResponse,
                                                    Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses,
                                                    Map<EnumFacet, MultiSearchItem<?>> facetResponses,
                                                    ISearchFactory<SearchResult, SearchResponseDTO> transformFactory,
                                                    LinkedHashMap<String, List<String>> cachedData) {
    SearchResponseDTO transformedResponse = transformFactory.transform(firstResponse, responses,
      firstResponse.hits().total().value(), cachedData);
    return mergeTransformedResponseWithFacets(facetResponses, transformFactory, transformedResponse, cachedData);
  }

  private SearchResponseDTO mergeResponseWithFacets(SearchResponse<?> firstResponse,
                                                    SearchResponse<?> fieldsAndHighlightResponse,
                                                    Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses,
                                                    Map<EnumFacet, MultiSearchItem<?>> facetResponses) {

    SearchResponseDTO response = new SearchResponseDTO();
    List<SearchResult> results = new ArrayList<>();
    response.setExecutionTime(firstResponse.took());

    if (fieldsAndHighlightResponse != null) {
      response.setExecutionTime(response.getExecutionTime() + fieldsAndHighlightResponse.took());
      for (Hit<?> hit : fieldsAndHighlightResponse.hits().hits()) {
        String nomClassConfiguration = ElasticResponseUtil.extractFirstMatchedQueryName(hit);
        AbstractSearchFactory factory;
        try {
          Class<?> clazz = Class.forName(nomClassConfiguration);
          Constructor<?> constructor = clazz.getConstructor();
          FondConfiguration instance = (FondConfiguration) constructor.newInstance();
          factory = instance.getFactory();
        } catch (ClassNotFoundException | NoSuchMethodException | SecurityException
                 | InstantiationException | IllegalAccessException | IllegalArgumentException
                 | InvocationTargetException e) {
          throw new TechnicalException("Impossible de retrouver la classe factory associée à " + nomClassConfiguration, e);
        }

        SearchResult aaa = factory.transformResult(hit, responses.get(hit.id()), firstResponse.hits().total().value());
        results.add(aaa);
      }
    }

    response.setTotalResultNumber(firstResponse.hits().total().value());
    response.getResults().addAll(results);

    return mergeTransformedResponseWithFacets(facetResponses, SearchAllFactory.getInstance(), response);
  }

  private SearchResponseDTO mergeTransformedResponseWithFacets(
    Map<EnumFacet, MultiSearchItem<?>> facetResponses,
    ISearchFactory<SearchResult, SearchResponseDTO> transformFactory,
    SearchResponseDTO transformedResponse) {

    transformedResponse.getFacets().clear();
    for (Entry<EnumFacet, MultiSearchItem<?>> entry : facetResponses.entrySet()) {
      SearchResponseDTO transformedFacet = transformFactory.transform(entry.getValue());
      Optional<Facet> facetResponse = transformedFacet.getFacets().stream()
        .filter(Objects::nonNull)
        .filter(f -> f.getFacetElem().equals(entry.getKey().toString())).findFirst();

      // pour la gestion de la checkbox du pdc des juri et cetat
      facetResponse = initPdcCheckbox(entry, transformedFacet, facetResponse, transformedResponse);

      facetResponse.ifPresent(facet -> transformedResponse.getFacets().add(facet));
    }
    return transformedResponse;
  }

  private SearchResponseDTO mergeTransformedResponseWithFacets(
    Map<EnumFacet, MultiSearchItem<?>> facetResponses,
    ISearchFactory<SearchResult, SearchResponseDTO> transformFactory,
    SearchResponseDTO transformedResponse,
    LinkedHashMap<String,List<String>> cachedData) {

    transformedResponse.getFacets().clear();
    for (Entry<EnumFacet, MultiSearchItem<?>> entry : facetResponses.entrySet()) {
      SearchResponseDTO transformedFacet = transformFactory.transform(entry.getValue(), cachedData);
      Optional<Facet> facetResponse = transformedFacet.getFacets().stream()
        .filter(Objects::nonNull)
        .filter(f -> f.getFacetElem().equals(entry.getKey().toString())).findFirst();

      // pour la gestion de la checkbox du pdc des juri et cetat
      facetResponse = initPdcCheckbox(entry, transformedFacet, facetResponse, transformedResponse);

      facetResponse.ifPresent(facet -> transformedResponse.getFacets().add(facet));
    }
    return transformedResponse;
  }

  private Optional<Facet> initPdcCheckbox(Entry<EnumFacet, MultiSearchItem<?>> entry, SearchResponseDTO transformedFacet,
                                          Optional<Facet> facetResponse, SearchResponseDTO transformedResponse) {

    if(entry.getKey().getName().equals(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName())
      && request.getFond().name().equals("CETAT") && transformedFacet.getFacets().stream()
      .noneMatch(f -> f.getFacetElem().equals(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.toString()))) {

      Facet facet = new Facet();
      facet.setFacetElem(entry.getKey().getName());
      facet.setField(entry.getKey().getField());
      transformedFacet.getFacets().add(facet);
      facetResponse = transformedFacet.getFacets().stream()
        .filter(Objects::nonNull)
        .filter(f -> f.getFacetElem().equals(entry.getKey().getName())).findFirst();
    }

    if (request.getRecherche().getFiltres().stream().anyMatch(reqF -> reqF.getFacette().equals(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.name()))
      && facetResponse.isPresent() && facetResponse.get().getField().equals(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField())
      && !request.getRecherche().getFiltres().isEmpty()) {
      Optional<FiltreDTO > filtre = request.getRecherche().getFiltres().stream()
        .filter(reqF -> reqF.getFacette().equals(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.name()))
        .findFirst();
      if (filtre.isPresent() && !filtre.get().getValeurs().isEmpty()) {
        Map<String, Integer> checkboxMap = new HashMap<>();
        checkboxMap.put(PlanDeClassement.T.getValue(), (int) transformedResponse.getTotalResultNumber());
        facetResponse.get().setValues(checkboxMap);
      }
    }
    return facetResponse;
  }

  private ISearchFactory<SearchResult, SearchResponseDTO> getTransformFactoryFromFond(
    FondRecherche fondRecherche) {
    return switch (fondRecherche) {
      case JORF -> JorfSearchFactory.getInstance();
      case CETAT -> CetatSearchFactory.getInstance();
      case CNIL -> CnilSearchFactory.getInstance();
      case LODA_DATE -> LawDecreeReleaseDateFactory.getInstance();
      case LODA_ETAT -> LawDecreeLegalStatusFactory.getInstance();
      case CODE_DATE -> CodeReleaseDateFactory.getInstance();
      case CODE_ETAT -> CodeLegalStatusFactory.getInstance();
      case KALI -> KaliSearchFactory.getInstance();
      case JURI -> JuriSearchFactory.getInstance();
      case CONSTIT -> ConstitSearchFactory.getInstance();
      case CIRC -> CircSearchFactory.getInstance();
      case ACCO -> AccoSearchFactory.getInstance();
      case JUFI -> JufiSearchFactory.getInstance();
      default -> SearchAllFactory.getInstance();
    };
  }

  public SearchRequestDTO getRequest() {
    return request;
  }

  public SearchRequest getPrimaryRequest() {
    return primaryRequest;
  }

  public SearchResponse<?> getPrimaryResponse() {
    return primaryResponse;
  }

  public Map<String, Map<ResultConfiguration, RequestItem.Builder>> getSecondaryRequests() {
    return secondaryRequests;
  }

  public Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> getSecondaryResponses() {
    return secondaryResponses;
  }

  public Map<EnumFacet, RequestItem> getFacetRequests() {
    return facetRequests;
  }

  public Map<EnumFacet, MultiSearchItem<?>> getFacetResponses() {
    return facetResponses;
  }

  public Map<FondConfiguration, SearchRequest> getJoinedRequests() {
    return joinedRequests;
  }

  public Map<FondConfiguration, MultiSearchItem<?>> getJoinedResponses() {
    return joinedResponses;
  }

  public SearchResponseDTO getTransformedResponses() {
    return transformedResponses;
  }
}
