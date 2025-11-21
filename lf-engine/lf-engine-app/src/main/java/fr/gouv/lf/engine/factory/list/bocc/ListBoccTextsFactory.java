package fr.gouv.lf.engine.factory.list.bocc;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.*;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation.Builder.ContainerBuilder;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.core.enums.DepartmentBocc;
import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.commons.impl.enums.BoccFacetReference;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccListRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.service.SortUtil;
import fr.gouv.lf.engine.util.FundUtils;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.Map.Entry;

/**
 * Classe utilisee pour gerer la construction des requetes et la transformation
 * des reponses ElasticSearch pour les textes BOCC unitaires.
 *
 * @author Sopra-Steria.
 */

@Component
public class ListBoccTextsFactory {

  private static final EsIndexEnum[] INDEX_BOCC = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_BOCC };
  private static final String ES_FIELD_ID_TECH_INJ = "idTechInjection";
  private static final String ES_FIELD_TEXTS = "texts";
  private static final String ES_FIELD_TEXTS_DEP = "texts.department";
  private static final String ES_FIELD_TEXTS_DATE = "texts.texteDate";
  private static final String ES_FIELD_TEXTS_NUM_ANN = "texts.numAnn";
  private static final String ES_FIELD_TEXTS_IDCC = "texts.idccs";
  private static final String ES_FIELD_AGG_COUNT_DEP = "count_department";
  private static final String ES_FIELD_AGG_COUNT_IDCC = "count_idccs";
  private static final String ES_LABEL_NESTED_DOC = "nested_doc";
  private static final String ES_LABEL_SPANS_INNER_HITS = "spansInnerHit";
  private static final String ES_LABEL_LIST_DEPARTMENTS = "list_departments";
  private static final String ES_LABEL_LIST_IDCCS = "list_idccs";
  private static final String ES_FIELD_TEXTS_TITLE = "texts.title.search";


  // Constructeur prive.
  public ListBoccTextsFactory() {
  }

  /**
   * Methode permettant de construire une requete de recherche des BOCC unitaires.
   * Dans le cas d'une recherche avec parametres de facettes (@code isFirstSearch}
   * a false, generation d'une recherche specifique.
   *
   * @param request Requete contenant les parametres de recherche.
   * @param isFirstSearch {@code true} s'il s'agit d'une recherche sans parametres de facette,
   * {@code false} sinon.
   * @return Requete construire a executer dans l'index {@code
   */
  public SearchRequest build(BoccListRequest request, boolean isFirstSearch) {
    if(isFirstSearch) {
      // Recherche sans parametres de facettes.
      return buildFirstSearch(request);
    } else {
      // Recherche avec parametres de facettes.
      return buildWithSearchParams(request);
    }
  }

  /**
   * Methode permettant de construire la requete des textes unitaires BOCC sans parametres
   * de facettes.
   *
   * @param request Requete contenant les parametres de recherche.
   * @return La requete des textes unitaires BOCC sans parametres de facettes.
   */
  private SearchRequest buildFirstSearch(BoccListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_BOCC);
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    SortOrder sortOrder = getSortOrder(request.getSortValue());

    ContainerBuilder nestedAggregation = new Aggregation.Builder().nested(na -> na.path(ES_FIELD_TEXTS));
    // Recuperation des textes unitaires BOCC.
    if(StringUtils.isNotEmpty(request.getSortValue()) && request.getSortValue().equals(BoccSort.BOCC_SORT_NUM_ASC.name())) {
      nestedAggregation.aggregations(ES_FIELD_TEXTS, a -> a
        .topHits(tha -> tha
          .from(getFromFirstSearch(request.getPageNumber(), request.getPageSize()))
          .sort(so -> so.field(fs -> fs.field(ES_FIELD_TEXTS_NUM_ANN).order(SortOrder.Asc)))
          .size(request.getPageSize())
        ));
    }else {
      nestedAggregation.aggregations(ES_FIELD_TEXTS, a -> a
        .topHits(tha -> tha
          .from(getFromFirstSearch(request.getPageNumber(), request.getPageSize()))
          .sort(so -> so.field(fs -> fs.field(ES_FIELD_TEXTS_DATE).order(sortOrder)))
          .size(request.getPageSize())
        ));
    }

    // Aggregation sur les emetteurs de BOCC.
    nestedAggregation.aggregations(ES_FIELD_AGG_COUNT_DEP, a -> a.terms(ta -> ta.field(ES_FIELD_TEXTS_DEP).size(5000)));
    // Aggregation sur les IDCCS.
    nestedAggregation.aggregations(ES_FIELD_AGG_COUNT_IDCC, a -> a.terms(ta -> ta.field(ES_FIELD_TEXTS_IDCC).size(request.getPageSize())));
    if(StringUtils.isNotEmpty(request.getIdMainBocc())) {
      // Filtrage sur l'idTechInjection du BOCC global contenant les textes unitaires.
      FundUtils.addMustToQuery(Collections.singletonList(request.getIdMainBocc()), ES_FIELD_ID_TECH_INJ, boolQuery);
    }

    searchRequest.size(0);
    searchRequest.query(boolQuery.build()._toQuery());
    searchRequest.aggregations(ES_LABEL_NESTED_DOC, nestedAggregation.build());

    return searchRequest.build();
  }

  /*Methode permettant de fixer le from pour une recherche sans parametres de facettes.
   *
   *@param pageNumber Numero de page.
   *@param pageSize Nombre de resultats / page.
   *@return La valeur du from.
   */
  private int getFromFirstSearch(int pageNumber, int pageSize) {
    if(pageNumber == 1) {
      return 0;
    } else {
      return ((pageNumber -1) * pageSize);
    }
  }

  /**
   * Methode permettant de recuperer la taille de page pour une recherche
   * sans parametres de facettes.
   *
   * @param pageSize Nombre de resultats / page.
   * @param pageNumber Numero de page.
   * @return Taille de page.
   */
  private int getSizeFirstSearch(int pageSize, int pageNumber){
    if(pageNumber == 1) {
      return pageSize - 1;
    } else {
      return pageSize;
    }
  }

  /**
   * Methode permettant de construire la requete des textes unitaires BOCC avec parametres
   * de facettes.
   *
   * @param request Requete contenant les parametres de recherche.
   * @return La requete des textes unitaires BOCC avec parametres de facettes.
   */
  private SearchRequest buildWithSearchParams(BoccListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_BOCC);
    // Indique si des emetteurs de BOCC ont ete selectionnes.
    boolean hasSelectedDepartments = CollectionUtils.isNotEmpty(request.getDepartments());
    // Indique si des IDCC ont ete selectionnes.
    boolean hasIdccs = CollectionUtils.isNotEmpty(request.getIdccs());
    boolean hasTitre = StringUtils.isNotBlank(request.getTitre());
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    BoolQuery.Builder boolQueryIntoNested = new BoolQuery.Builder();
    // Pour la selection des emetteurs de BOCC, ajout d'une should ou must query en fonction des cas.
    if(hasSelectedDepartments && !hasIdccs && !hasTitre || hasSelectedDepartments && !hasIdccs && hasTitre) {
      addShouldToBoolQuery(request.getDepartments(), boolQueryIntoNested, ES_FIELD_TEXTS_DEP);
      boolQueryIntoNested.minimumShouldMatch("1");
    } else if(hasSelectedDepartments && hasIdccs) {
      addMustToBoolQuery(request.getDepartments(), boolQueryIntoNested, ES_FIELD_TEXTS_DEP);
    }
    // Pour les IDCCs, ajout d'une should query (possibilite de plusieurs IDCCs par
    // texte unitaire BOCC).
    if(hasIdccs ) {
      addShouldToBoolQuery(request.getIdccs(), boolQueryIntoNested, ES_FIELD_TEXTS_IDCC);
      boolQueryIntoNested.minimumShouldMatch("1");
    }
    // ajout du titre pour le filtrage
    if (hasTitre) {
      addMatchQueryIntoMustOfBoolQuery(Arrays.asList(request.getTitre()), boolQueryIntoNested, ES_FIELD_TEXTS_TITLE);
    }


    String sortValue = request.getSortValue();
    BoccSort sort = StringUtils.isNotEmpty(sortValue) ? BoccSort.valueOf(sortValue) : BoccSort.BOCC_SORT_NUM_ASC;
    boolQuery.must(MatchQuery.of(mq -> mq.field(ES_FIELD_ID_TECH_INJ).query(request.getIdMainBocc()))._toQuery());
    boolQuery.should(NestedQuery.of(nq -> nq
        .path(ES_FIELD_TEXTS)
        .query(boolQueryIntoNested.build()._toQuery())
        .scoreMode(ChildScoreMode.None)
        // Recuperation des textes BOCC unitaires.
        .innerHits(ih -> ih
          .name(ES_LABEL_SPANS_INNER_HITS)
          .docvalueFields(faf -> faf.field("spans.duration"))
          .size(getSizeFirstSearch(request.getPageSize(), request.getPageNumber()))
          .from(getFromSearchWithParams(request.getPageSize(), request.getPageNumber()))
          .sort(SortUtil.getInstance().buildSort(sort, Boolean.FALSE)[0])
        )
      )._toQuery()
    );

    searchRequest.query(boolQuery.build()._toQuery());
    searchRequest.aggregations(ES_LABEL_NESTED_DOC, a -> a.nested(na -> na
          .path(ES_FIELD_TEXTS)
        )
        // Aggregation sur les emetteurs de BOCC.
        .aggregations(ES_FIELD_AGG_COUNT_DEP, agg -> agg.terms(ta -> ta.field(ES_FIELD_TEXTS_DEP).size(5000)))
        // Aggregation sur les IDCCs de BOCC.
        .aggregations(ES_FIELD_AGG_COUNT_IDCC, agg -> agg.terms(ta -> ta.field(ES_FIELD_TEXTS_IDCC)))
    );

    return searchRequest.build();
  }

  /**
   * Methode permettant de construire la requete de chargement des facettes utilisees pour le fonds BOCC (textes unitaires).
   *
   * @param request Requete contenant les parametres de recherche.
   * @param isFirstSearch {@code true} s'il s'agit d'une premiere recherche (sans elements selectionnes dans les facettes)
   * et {@code false} sinon.
   * @return La requete de chargement des facettes utilisees pour le fonds BOCC (textes unitaires).
   */
  public SearchRequest buildFacetsRequests(BoccListRequest request, boolean isFirstSearch) {
    if(isFirstSearch) {
      BoccListRequest copyRequest = new BoccListRequest();
      copyRequest.setIdMainBocc(request.getIdMainBocc());
      return buildFacetsRequests(copyRequest);
    } else {
      return buildFacetsRequests(request);
    }
  }

  /**
   * Methode permettant de generer une liste de requetes pour les facettes BOCC.
   *
   * @param originRequest Requete originale, contenant les parametres de recherche/filtrage.
   * @param isFirstSearch {@code true} s'il s'agit d'une premiere recherche (sans elements selectionnes dans les facettes)
   * et {@code false} sinon.
   * @return Une liste de requetes pour les facettes BOCC.
   */
  public Map<String, SearchRequest> buildMapForFacetsRequests(BoccListRequest originRequest, boolean isFirstSearch){
    Map<String, SearchRequest> facetsRequests = new HashMap<>();
    facetsRequests.put(BoccFacetReference.ALL_VALUES.name(),
      buildFacetsRequests(computeRequest(originRequest, BoccFacetReference.ALL_VALUES), isFirstSearch));
    if(!isFirstSearch) {
      facetsRequests.put(BoccFacetReference.DEP_VALUES_WITH_PARAMS.name(),
        buildFacetsRequests(computeRequest(originRequest, BoccFacetReference.DEP_VALUES_WITH_PARAMS), Boolean.FALSE));
      facetsRequests.put(BoccFacetReference.IDCC_VALUES_WITH_PARAMS.name(),
        buildFacetsRequests(computeRequest(originRequest, BoccFacetReference.IDCC_VALUES_WITH_PARAMS), Boolean.FALSE));
      facetsRequests.put(BoccFacetReference.TITLE_VALUE_WITH_PARAMS.name(),
        buildFacetsRequests(computeRequest(originRequest, BoccFacetReference.TITLE_VALUE_WITH_PARAMS), Boolean.FALSE));
      facetsRequests.put(BoccFacetReference.SPECIFIC_VALUES.name(),
        buildFacetsRequests(computeRequest(originRequest, BoccFacetReference.SPECIFIC_VALUES), Boolean.FALSE));
      facetsRequests.put(BoccFacetReference.TITLE_IDCC_SPECIFIC_VALUES.name(),
        buildFacetsRequests(computeRequest(originRequest, BoccFacetReference.TITLE_IDCC_SPECIFIC_VALUES), Boolean.FALSE));
    }
    return facetsRequests;
  }

  /**
   * Methode permettant de generer l'objet de requete avec les parametres dedies en fonction
   * du type de facette.
   *
   * @param originRequest Requete originale, contenant les parametres de recherche/filtrage.
   * @param facetReference Reference de la facette definie dans {@link BoccFacetReference}.
   * @return Objet de requete genere avec les parametres dedies.
   */
  private BoccListRequest computeRequest(BoccListRequest originRequest, BoccFacetReference facetReference) {
    BoccListRequest request = new BoccListRequest();
    request.setIdMainBocc(originRequest.getIdMainBocc());
    if (BoccFacetReference.DEP_VALUES_WITH_PARAMS.equals(facetReference)) {
      request.setDepartments(originRequest.getDepartments());
    } else if (BoccFacetReference.IDCC_VALUES_WITH_PARAMS.equals(facetReference)) {
      request.setIdccs(originRequest.getIdccs());
    }else if (BoccFacetReference.TITLE_VALUE_WITH_PARAMS.equals(facetReference)) {
      request.setTitre(originRequest.getTitre());
    }else if (BoccFacetReference.SPECIFIC_VALUES.equals(facetReference)) {
      request.setDepartments(originRequest.getDepartments());
      request.setTitre(originRequest.getTitre());
    }
    else if (BoccFacetReference.TITLE_IDCC_SPECIFIC_VALUES.equals(facetReference)) {
      request.setIdccs(originRequest.getIdccs());
      request.setTitre(originRequest.getTitre());
    }
    return request;
  }

  /**
   * Methode permettant de construire la requete de chargement des facettes utilisees pour le fonds BOCC (textes unitaires).
   *
   * @param request Requete contenant les parametres de recherche.
   * @return La requete de chargement des facettes utilisees pour le fonds BOCC (textes unitaires) pour une premiere recherche.
   */
  public SearchRequest buildFacetsRequests(BoccListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_BOCC);
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    if(StringUtils.isNotBlank(request.getIdMainBocc())) {
      boolQuery.filter(TermQuery.of(tq -> tq.field(ES_FIELD_ID_TECH_INJ).value(request.getIdMainBocc()))._toQuery());
    }

    BoolQuery.Builder boolqueryFilter = new BoolQuery.Builder()
      .must(QueryBuilderUtils.buildTermsCriteria(request.getDepartments(), ES_FIELD_TEXTS_DEP))
      .must(QueryBuilderUtils.buildTermsCriteria(request.getIdccs(), ES_FIELD_TEXTS_IDCC));
    if(StringUtils.isNotBlank(request.getTitre())) {
      boolqueryFilter.must(MatchQuery.of(mq -> mq.field(ES_FIELD_TEXTS_TITLE).query(request.getTitre()))._toQuery());
    }

    searchRequest.query(boolQuery.build()._toQuery());
    searchRequest.aggregations(ES_LABEL_NESTED_DOC, a -> a
      .nested(na -> na.path(ES_FIELD_TEXTS))
      .aggregations("inner", sa -> sa
        .filter(boolqueryFilter.build()._toQuery())
        .aggregations(ES_LABEL_LIST_DEPARTMENTS, ssa -> ssa
          .terms(ta -> ta
            .field(ES_FIELD_TEXTS_DEP)
            .size(5000)
          )
          .aggregations("count_departments", sssa -> sssa
            .cardinality(CardinalityAggregation.of(ca -> ca.field(ES_FIELD_TEXTS_DEP))))
        )
        .aggregations(ES_LABEL_LIST_IDCCS, ssa -> ssa
          .terms(ta -> ta
            .field(ES_FIELD_TEXTS_IDCC)
            .size(5000)
          )
          .aggregations(ES_FIELD_AGG_COUNT_IDCC, sssa -> sssa
            .cardinality(CardinalityAggregation.of(ca -> ca.field(ES_FIELD_TEXTS_IDCC))))
        )
      )
    );
    searchRequest.size(0);

    return searchRequest.build();
  }

  /**
   * Methode permettant de retourner le point de depart d'une nouvelle pagination
   * en cas de saut de page, pour une recherche avec parametres de facettes.
   *
   * @param pageSize Nombre de resultats / page.
   * @param pageNumber Numero de page.
   * @return Le point de depart d'une nouvelle pagination
   * en cas de saut de page.
   */
  private int getFromSearchWithParams(int pageSize, int pageNumber) {
    if(pageNumber == 1) {
      return 0;
    } else {
      return pageSize * (pageNumber - 1);
    }
  }

  /**
   * Methode permettant d'ajouter une {@code must} query au {@code BoolQueryBuilder}.
   *
   * @param selectedItems Items a ajouter au builder.
   * @param boolQueryIntoNested Requete nested a enrichir.
   * @param field Champs cible dans ElasticSearch.
   */
  private void addMustToBoolQuery(List<String> selectedItems, BoolQuery.Builder boolQueryIntoNested, String field) {
    if (CollectionUtils.isNotEmpty(selectedItems)) {
      selectedItems.forEach(value -> boolQueryIntoNested
        .must(TermQuery.of(tq -> tq.field(field).value(value))._toQuery()));
    }
  }

  /**
   * Methode permettant d'ajouter une {@code must} query au {@code BoolQueryBuilder} ajout d'un match.
   *
   * @param selectedItems Items a ajouter au builder.
   * @param boolQueryIntoNested Requete nested a enrichir.
   * @param field Champs cible dans ElasticSearch.
   */
  private void addMatchQueryIntoMustOfBoolQuery(List<String> selectedItems, BoolQuery.Builder boolQueryIntoNested, String field) {
    if (CollectionUtils.isNotEmpty(selectedItems)) {
      selectedItems.forEach(value -> boolQueryIntoNested.must(MatchQuery.of(mq -> mq.field(field).query(value))._toQuery()));
    }
  }
  /**
   * Methode permettant d'ajouter une {@code should} query au {@code BoolQueryBuilder}.
   *
   * @param selectedItems Items a ajouter au builder.
   * @param boolQueryIntoNested Requete nested a enrichir.
   * @param field Champs cible dans ElasticSearch.
   */
  private void addShouldToBoolQuery(List<String> selectedItems, BoolQuery.Builder boolQueryIntoNested, String field) {
    if (CollectionUtils.isNotEmpty(selectedItems)) {
      selectedItems.forEach(value -> boolQueryIntoNested
        .should(TermQuery.of(tq -> tq.field(field).value(value))._toQuery()));
    }
  }

  /**
   * Methode permettant de retourner un tri de pages (ordre antechronologique ou chronologique).
   *
   * @param selectedTextsDateOrder Ordre de tri.
   * @return Un tri de pages (ordre antechronologique ou chronologique).
   */
  private SortOrder getSortOrder(String selectedTextsDateOrder) {
    if(StringUtils.isNotEmpty(selectedTextsDateOrder)) {
      if(BoccSort.BOCC_SORT_DESC.name().equals(selectedTextsDateOrder)) {
        return SortOrder.Desc;
      } else if(BoccSort.BOCC_SORT_ASC.name().equals(selectedTextsDateOrder) || BoccSort.BOCC_SORT_NUM_ASC.name().equals(selectedTextsDateOrder)) {
        return SortOrder.Asc;
      }
    }
    // Retour par defaut.
    return SortOrder.Desc;
  }

  /**
   * Methode permettant de transformer  une reponse issu d'ElasticSearch et concernant les BOCC unitaires.
   * Dans le cas d'une recherche avec parametres de facettes (@code isFirstSearch}
   * a false, trasnformationspecifique.
   *
   * @param searchResponse Reponse ElasticSearch.
   * @param isFirstSearch {@code true} s'il s'agit d'une recherche sans parametres de facette,
   * {@code false} sinon.
   * @param pdfFileNames Requete contenant les parametres de recherche.
   */
  public BoccTextsListResponse transform(SearchResponse<EsParutionBocc> searchResponse, boolean isFirstSearch, List<String> pdfFileNames) {
    if(isFirstSearch) {
      return transformFirstSearchResponse(searchResponse, pdfFileNames);
    } else {
      return transformWithSearchParams(searchResponse, pdfFileNames);
    }
  }

  /**
   * Methode permettant d'ajouter les facettes generees a la reponse transformee.
   *
   * @param transformedResponse Reponse transformee contenant les documents.
   * @param request Resultat de recherche pour les facettes completes.
   * @param m Resultat de recherche pour les elements selectionnes dans les facettes.
   * @param request Requete contenant les parametres de recherche.
   * @return Reponse transformee contenant les facettes generees.
   */
  public BoccTextsListResponse addFacetsToTransformedResponse(BoccTextsListResponse transformedResponse,
                                                              BoccListRequest request, Map<String, SearchResponse<EsTextBocc>> m) {
    SearchResponse<EsTextBocc> searchResponseFacetsAllValues = m.get(BoccFacetReference.ALL_VALUES.name());
    SearchResponse<EsTextBocc> searchResponseFacetsIdccValues = m.get(BoccFacetReference.IDCC_VALUES_WITH_PARAMS.name());
    SearchResponse<EsTextBocc> searchResponseFacetsSpecificValues = m.get(BoccFacetReference.SPECIFIC_VALUES.name());
    SearchResponse<EsTextBocc> searchResponseFacetsTitreValues = m.get(BoccFacetReference.TITLE_VALUE_WITH_PARAMS.name());
    SearchResponse<EsTextBocc> searchResponseDepParamsValues = m.get(BoccFacetReference.DEP_VALUES_WITH_PARAMS.name());
    SearchResponse<EsTextBocc> searchResponseTitleIdccParamsValues = m.get(BoccFacetReference.TITLE_IDCC_SPECIFIC_VALUES.name());
    if(searchResponseFacetsAllValues != null && searchResponseFacetsAllValues.aggregations() != null) {
      Map<String, Integer> facetAllValuesDepartment = getAggContent(searchResponseFacetsAllValues, ES_LABEL_LIST_DEPARTMENTS);
      Map<String, Integer> facetAllValuesIdccs = getAggContent(searchResponseFacetsAllValues, ES_LABEL_LIST_IDCCS);
      if(searchResponseFacetsSpecificValues != null && searchResponseFacetsSpecificValues.aggregations() != null) {
        Map<String, Integer> facetSpecificValuesDepartment = getAggContent(searchResponseFacetsSpecificValues, ES_LABEL_LIST_DEPARTMENTS);
        Map<String, Integer> facetTitleIdccValuesDepartment = getAggContent(searchResponseTitleIdccParamsValues, ES_LABEL_LIST_DEPARTMENTS);
        Map<String, Integer> facetTitreValuesDepartment = getAggContent(searchResponseFacetsTitreValues, ES_LABEL_LIST_DEPARTMENTS);
        Map<String, Integer> facetIdccValuesDepartment = getAggContent(searchResponseFacetsIdccValues, ES_LABEL_LIST_DEPARTMENTS);
        Map<String, Integer> facetSpecificValuesIdccs = getAggContent(searchResponseFacetsSpecificValues, ES_LABEL_LIST_IDCCS);
        Map<String, Integer> facetIdccsDepValues = getAggContent(searchResponseDepParamsValues, ES_LABEL_LIST_IDCCS);
        Map<String, Integer> facetIdccsTitreValues = getAggContent(searchResponseFacetsSpecificValues, ES_LABEL_LIST_IDCCS);
        // Merge des map avec l'ensemble des valeurs et les valeurs specifiques.
        facetSpecificValuesDepartment = computeUpdateMapOfDepartments(facetSpecificValuesDepartment);
        facetIdccValuesDepartment = computeUpdateMapOfDepartments(facetIdccValuesDepartment);
        facetTitreValuesDepartment = computeUpdateMapOfDepartments(facetTitreValuesDepartment);
        facetTitleIdccValuesDepartment = computeUpdateMapOfDepartments(facetTitleIdccValuesDepartment);
        // Mise a jour des facettes.
        updateTransformedResponseWithFacets(transformedResponse, request, facetAllValuesDepartment,
          facetAllValuesIdccs, facetSpecificValuesDepartment, facetSpecificValuesIdccs, facetIdccsDepValues,facetIdccsTitreValues,facetTitreValuesDepartment,facetIdccValuesDepartment,facetTitleIdccValuesDepartment);
      }
      else {
        // Mise a jour des elements de facettes avec l'ensemble des valeurs pour les emetteurs & IDCCs.
        transformedResponse.setDepartments(createFacet(facetAllValuesDepartment, ListBoccFacet.DEPARTMENT.getField()));
        transformedResponse.setIdccs(createFacet(facetAllValuesIdccs, ListBoccFacet.IDCC.getField()));
      }
    }
    return transformedResponse;
  }

  /**
   * Methode permettant d'ajouter les valeurs de facettes a la reponse transformee, en fonction de certaines conditions.
   *
   * @param transformedResponse Reponse transformee contenant les documents.
   * @param request  Requete contenant les parametres de recherche.
   * @param facetAllValuesDepartment Map contenant toutes les valeurs pour les emetteurs.
   * @param facetAllValuesIdccs Map contenant toutes les valeurs pour les idccs.
   * @param facetSpecificValuesDepartment Map contenant les valeurs specifiques pour les emetteurs.
   * @param facetSpecificValuesIdccs Map contenant les valeurs specifiques pour les idccs.
   * @param facetIdccsDepValues Map contenant les IDCCs correspondants a l'emetteur selectionne.v
   * @param facetIdccsTitreValues
   * @param facetTitreValuesDepartment
   * @param facetIdccValuesDepartment
   * @param facetTitleIdccValuesDepartment
   */
  private void updateTransformedResponseWithFacets(BoccTextsListResponse transformedResponse, BoccListRequest request,
                                                   Map<String, Integer> facetAllValuesDepartment, Map<String, Integer> facetAllValuesIdccs,
                                                   Map<String, Integer> facetSpecificValuesDepartment, Map<String, Integer> facetSpecificValuesIdccs,
                                                   Map<String, Integer> facetIdccsDepValues, Map<String, Integer> facetIdccsTitreValues,
                                                   Map<String, Integer> facetTitreValuesDepartment, Map<String, Integer> facetIdccValuesDepartment,
                                                   Map<String, Integer> facetTitleIdccValuesDepartment) {
    // MAJ de la facette des emetteurs uniquement (si un emetteur et un ou plusieurs idccs de selectionne).
    if(StringUtils.isNotBlank(request.getTitre()) && !request.getIdccs().isEmpty()) {
      transformedResponse.setDepartments(
        createFacet(facetTitleIdccValuesDepartment, ListBoccFacet.DEPARTMENT.getField()));
      transformedResponse.setIdccs(
        createFacet(facetIdccsTitreValues, ListBoccFacet.IDCC.getField()));
    }
    else if(StringUtils.isNotBlank(request.getTitre())) {
      transformedResponse.setDepartments(
        createFacet(facetTitreValuesDepartment, ListBoccFacet.DEPARTMENT.getField()));
      transformedResponse.setIdccs(
        createFacet(facetIdccsTitreValues, ListBoccFacet.IDCC.getField()));
    }
    else if(!request.getIdccs().isEmpty() && !request.getDepartments().isEmpty()) {
      transformedResponse.setDepartments(
        createFacet(!request.getIdccs().isEmpty() ? facetIdccValuesDepartment : facetAllValuesDepartment,
          ListBoccFacet.DEPARTMENT.getField()));
      transformedResponse.setIdccs(
        createFacet(facetIdccsDepValues, ListBoccFacet.IDCC.getField()));
    } else {
      // Mise a jour de la facette des emetteurs avec les nouvelles valeurs si un ou plusieurs IDCCs sont selectionnes.
      // Autrement, on prend la liste par defaut.
      transformedResponse.setDepartments(createFacet(
        !request.getIdccs().isEmpty() ? facetIdccValuesDepartment : facetAllValuesDepartment,
        ListBoccFacet.DEPARTMENT.getField()));
      // Mise a jour de la facette des idccs avec les nouvelles valeurs si un ou plusieurs emetteurs sont selectionnes.
      // Autrement, on prend la liste par defaut.
      transformedResponse.setIdccs(createFacet(
        !request.getDepartments().isEmpty() ? facetSpecificValuesIdccs : facetAllValuesIdccs,
        ListBoccFacet.IDCC.getField()));
    }
  }

  /**
   * Methode permettant de mettre a jour la map contenant les valeurs specifiques pour les emetteurs.
   *
   * @param facetSpecificValuesDepartment Map contenant les valeurs specifiques pour les emetteurs.
   * @return Map mise a jour.
   */
  private static Map<String, Integer>  computeUpdateMapOfDepartments(Map<String, Integer> facetSpecificValuesDepartment) {
    Map<String, Integer> updatedMapOfDepartments = new HashMap<>();
    for (DepartmentBocc departmentBocc : DepartmentBocc.values()) {
      updatedMapOfDepartments.put(departmentBocc.getLabel(), 0);
    }
    for (Entry<String, Integer> entry : facetSpecificValuesDepartment.entrySet()) {

      switch (DepartmentBocc.fromString(entry.getKey())) {
        case TRA :
        case AGR : updatedMapOfDepartments.put(entry.getKey(), entry.getValue());
          break;
        default: break;

      }
    }
    return updatedMapOfDepartments;
  }

  /**
   * Methode permettant de recuperer le contenu d'une TermsAggregation.
   *
   * @param sr Resultat de recherche provenant d'ElasticSearch.
   * @param facetName Nom de la facette cible.
   * @return Contenu d'une TermsAggregation.
   */
  private Map<String, Integer> getAggContent(SearchResponse<EsTextBocc> sr, String facetName) {
    Map<String, Integer> m = new HashMap<>();
    if (sr.aggregations() != null) {
      Map<String, Aggregate> aggsMap = sr.aggregations();
      NestedAggregate pn = aggsMap.get(ES_LABEL_NESTED_DOC).nested();
      Map<String, Aggregate> aggregations = pn.aggregations();
      if (aggregations != null) {
        FilterAggregate pf = aggregations.get("inner").filter();
        Map<String, Aggregate> aggsPf = pf.aggregations();
        if (aggsPf != null) {
          return computeFacetMapValues(aggsPf.get(facetName).sterms());
        }
      }
    }
    return m;
  }

  /**
   * Methode permettant de decomposer la TermsAggregation en map.
   *
   * @param termAgg TermsAggregation cible.
   * @return Map correspondant au contenu de la TermsAggregation.
   */
  private Map<String, Integer> computeFacetMapValues(StringTermsAggregate termAgg){
    Map<String, Integer> m = new HashMap<>();
    for (StringTermsBucket entry : termAgg.buckets().array()) {
      m.put(entry.key().stringValue(), Math.toIntExact(entry.docCount()));
    }
    return m;
  }

  /**
   * Methode permettant de transformer la reponse ElasticSearch dans le cas d'une recherche
   * sans parametres de facettes.
   *
   * @param searchResponse Reponse ElasticSearch.
   * @return La reponse transformee.
   */
  private BoccTextsListResponse transformFirstSearchResponse(SearchResponse<EsParutionBocc> searchResponse, List<String> pdfFileNames) {
    List<EsTextBocc> texts = new ArrayList<>();
    BoccTextsListResponse response = new BoccTextsListResponse();
    if(searchResponse.aggregations() != null) {
      Map<String, Aggregate> agg = searchResponse.aggregations();
      NestedAggregate pn = agg.get(ES_LABEL_NESTED_DOC).nested();
      Map<String, Aggregate> aggregations = pn.aggregations();
      if(aggregations != null) {
        TopHitsAggregate topHitsTexts = aggregations.get(ES_FIELD_TEXTS).topHits();
        for (Hit<JsonData> sh : topHitsTexts.hits().hits()) {
          EsTextBocc data;
          try {
            data = sh.source().to(EsTextBocc.class);
          } catch (Exception e) {
            throw new RuntimeException(e);
          }
          if (data != null) {
            pdfFileNames.add(data.getFileName());
            texts.add(data);
          }
        }
        response.setTexts(texts);
        response.setTotalResultNumber(pn.docCount());
      }
    }
    return response;
  }

  /**
   * Methode permettant de transformer la reponse ElasticSearch dans le cas d'une recherche
   * avec parametres de facettes.
   *
   * @param searchResponse Reponse ElasticSearch.
   * @param pdfFileNames Requete contenant les parametres de recherche.
   * @return La reponse transformee.
   */
  private BoccTextsListResponse transformWithSearchParams(SearchResponse<EsParutionBocc> searchResponse, List<String> pdfFileNames) {
    List<EsTextBocc> texts = new ArrayList<>();
    long size = 0L;
    BoccTextsListResponse response = new BoccTextsListResponse();
    Map<String, Integer> selectedDepartmentsMap = new HashMap<>();
    Map<String, Integer> selectedIdccsMap = new HashMap<>();
    for (Hit<EsParutionBocc> sh : searchResponse.hits().hits()) {
      if (sh.innerHits() != null && sh.innerHits().get(ES_LABEL_SPANS_INNER_HITS) != null) {
        InnerHitsResult shs = sh.innerHits().get(ES_LABEL_SPANS_INNER_HITS);
        List<Hit<JsonData>> shArray = shs.hits().hits();
        size = shs.hits().total().value();
        if (shArray != null) {
          for (int i = 0; i < shArray.size(); i++) {
            transformAndPopulateForFacet(texts, shArray, i, selectedDepartmentsMap, selectedIdccsMap, pdfFileNames);
          }
        }
      }
    }
    response.setTexts(texts);
    response.setTotalResultNumber(size);
    return response;
  }

  /**
   * Methode permettant de mettre a jour les facettes en fonction des resultats obtenus.
   *
   * @param texts Liste de textes unitaires BOCC.
   * @param shArray Tableau de resultats de recherche ElasticSearch.
   * @param count Compteur.
   * @param selectedDepartmentsMap Valeurs d'emetteurs selectionnees.
   * @param selectedIdccsMap Valeurs d'idccs seelctionnees.
   */
  private void transformAndPopulateForFacet(List<EsTextBocc> texts, List<Hit<JsonData>> shArray, int count, Map<String, Integer> selectedDepartmentsMap,
                                            Map<String, Integer> selectedIdccsMap, List<String> pdfFileNames) {
    EsTextBocc data;
    try {
      data = shArray.get(count).source().to(EsTextBocc.class);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    if (data != null) {
      texts.add(data);
      pdfFileNames.add(data.getFileName());
    }
  }

  /**
   * Methode permettant de creer une facette a partir d'une map et du nom de la facette cible.
   *
   * @param m Map contenant les valeurs de facette.
   * @param facetName Nom de la facette cible.
   * @return Une facette a partir d'une map et du nom de la facette cible.
   */
  public Facet createFacet(Map<String, Integer > m, String facetName) {
    Facet facet = new Facet();
    if(!m.isEmpty()) {
      if(ListBoccFacet.IDCC.getField().equals(facetName)) {
        // Classement des IDCCs par ordre croissant.
        facet.setValues(sortByKey(m));
      } else {
        facet.setValues(m);
      }
    }
    return facet;
  }

  /**
   * Methode utiliser pour classer selon l'ordre croissant les IDCCS extraits.
   *
   * @param mapToSort Map a trier.
   * @return Une map triee selon l'ordre croissant.
   */
  private LinkedHashMap<String, Integer> sortByKey(Map<String, Integer> mapToSort){
    LinkedHashMap<String, Integer> sortedMap = new LinkedHashMap<>();
    Map<Integer, Integer> mapToSortAsInt = new HashMap<>();
    // Conversion du format des keys afin de permettre le tri.
    mapToSort.forEach((k, v) -> mapToSortAsInt.put(Integer.valueOf(k), v));
    // Application du treeMap.
    TreeMap<Integer, Integer> treeMap = new TreeMap<>(mapToSortAsInt);
    // Conversion des keys de la map en String.
    treeMap.forEach((k, v) -> sortedMap.put(k.toString(), v));
    return sortedMap;
  }

}
