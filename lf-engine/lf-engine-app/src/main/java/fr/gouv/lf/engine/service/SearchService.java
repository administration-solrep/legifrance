package fr.gouv.lf.engine.service;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.consult.GetSectionResponse;
import fr.gouv.lf.engine.api.model.response.search.*;
import fr.gouv.lf.engine.factory.get.GetSectionFactory;
import fr.gouv.lf.engine.factory.search.ISearchFactory;
import fr.gouv.lf.engine.factory.search.SearchAllFactory;
import fr.gouv.lf.engine.factory.search.legi.*;
import fr.gouv.lf.engine.factory.search.tab.*;
import fr.gouv.lf.search.execution.MultiRequest;
import fr.gouv.lf.search.factory.SearchRequestFactory;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;

@Service
public class SearchService extends ElasticService {

  private static final Logger logger = LoggerFactory.getLogger(SearchService.class);

  public SearchService() {
    // NOP
  }

  @Autowired
  protected GetSectionFactory getSectionFactory;

  @Autowired
  protected CanonicalVersionFactory canonicalVersionFactory;

  public SearchCanonicalVersionResponse searchCanonicalVersion(SearchCanonicalVersionRequest request) {
    SearchRequest.Builder searchRequest = canonicalVersionFactory.build(request.getCidText(), request.getDate(), request.getCidSection());
    SearchResponse<Object> responseCanonical = serviceGeneral.executeSearch(searchRequest.build(), Object.class);
    return canonicalVersionFactory.transform(responseCanonical);
  }


  public SearchCanonicalArticleVersionResponse searchCanonicalArticleVersion(ArticleRequest request) {
    SearchRequest searchRequest = canonicalVersionFactory.buildArticle(request.getId());
    SearchResponse<Article> responseCanonical = serviceGeneral.executeSearch(searchRequest, Article.class);
    return canonicalVersionFactory.transformArticle(responseCanonical);
  }

  public SearchNearestVersionResponse searchNearestVersion(SearchNearestVersionRequest request) {
    SearchRequest searchRequest = NearestVersionFactory.getInstance()
      .build(request.getCidText(), request.getDate(), request.getCidSection());

    SearchResponse<Object> responseNearestDate = serviceGeneral.executeSearch(searchRequest, Object.class);
    SearchTitle searchTitle = NearestVersionFactory.getInstance().transform(responseNearestDate);

    SearchNearestVersionResponse response = new SearchNearestVersionResponse();
    if (searchTitle != null) {
      response.setTitle(searchTitle);
      if (StringUtils.isNotBlank(request.getCidSection())) {
        searchRequest = getSectionFactory.build(request.getCidSection(), searchTitle.getStartDate()).build();
        SearchResponse<Section> sectionResponse = serviceGeneral.executeSearch(searchRequest, Object.class);
        GetSectionResponse transform = getSectionFactory
          .transform(sectionResponse, request.getCidSection(), searchTitle.getStartDate());

        if (transform != null && transform.getSection() != null) {
          response.setSectionTitle(transform.getSection().getTitre());
        } else {
          // On réessaye sans la date
          searchRequest = getSectionFactory.build(request.getCidSection()).build();
          sectionResponse = serviceGeneral.executeSearch(searchRequest, Object.class);
          transform = getSectionFactory.transform(sectionResponse, request.getCidSection(), searchTitle.getStartDate());
          if (transform != null && transform.getSection() != null) {
            response.setSectionTitle(transform.getSection().getTitre());
          }
        }
      }
    }
    return response;
  }

  public SearchResponseDTO search(SearchRequestDTO request) {
    if (FondRecherche.CODE_ETAT.equals(request.getFond())
      || FondRecherche.LODA_ETAT.equals(request.getFond())
      || FondRecherche.LODA_DATE.equals(request.getFond())
      || FondRecherche.CETAT.equals(request.getFond())
      || FondRecherche.CIRC.equals(request.getFond())
      || FondRecherche.CONSTIT.equals(request.getFond())
      || FondRecherche.JORF.equals(request.getFond())
      || FondRecherche.CODE_DATE.equals(request.getFond())
      || FondRecherche.JURI.equals(request.getFond())
      || FondRecherche.KALI.equals(request.getFond())
      || FondRecherche.ACCO.equals(request.getFond())
      || FondRecherche.CNIL.equals(request.getFond())
      || FondRecherche.ALL.equals(request.getFond())
      || FondRecherche.JUFI.equals(request.getFond())) {
      return searchMulti(request);
    }
    // FIXME Ajouter du stream dans searchResponse.
    SearchResponse<Object> response;
    Map<EnumFacet, SearchResponse<Object>> facetResponses = new HashMap<>();
    try {
      response = performRequest(SearchRequestFactory.createSearchRequestFromRecherche(request).build());
      for (Entry<EnumFacet, RequestItem> entry : SearchRequestFactory.createFacetSearchRequests(request).entrySet()) {
        facetResponses.put(entry.getKey(), performRequest(toSearchRequest(entry.getValue())));
      }
    } catch (IllegalStateException e) {
      TechnicalException technicalException = new TechnicalException("Problème dans la configuration du client de recherche.", e);
      logger.error(technicalException.getMessage(), technicalException);
      throw technicalException;
    }
    return mergeResponseWithFacets(response, facetResponses, getTransformFactoryFromRequest(request));
  }

  private SearchResponseDTO searchMulti(SearchRequestDTO request) {
    MultiRequest multiRequest = performMultiRequest(request);
    if (multiRequest.getTransformedResponses() != null) {
      return multiRequest.getTransformedResponses();
    } else {
      throw new TechnicalException("Un problème est survenu lors de l'interrogation du moteur de recherche. Retour vide.");
    }
  }

  /**
   * Crée une MultiRequest à partir d'un {@link SearchRequestDTO} et l'execute, en créant ou
   * récréant le client ES si celui-ci lance une {@link IllegalStateException}
   *
   * @param request
   * @return
   * @throws IOException
   */
  public MultiRequest performMultiRequest(SearchRequestDTO request) {
    MultiRequest multiRequest = new MultiRequest(request);
    try {
      multiRequest.execute(serviceGeneral.getReadClient());
    } catch (IllegalStateException e) {
      TechnicalException technicalException = new TechnicalException(
        "Problème dans la configuration du client de recherche.", e);
      logger.error(technicalException.getMessage(), technicalException);
      throw technicalException;
    }
    return multiRequest;
  }

  private SearchResponseDTO mergeResponseWithFacets(SearchResponse<Object> response,
                                                    Map<EnumFacet, SearchResponse<Object>> facetResponses,
                                                    ISearchFactory<SearchResult, SearchResponseDTO> transformFactory) {
    SearchResponseDTO transformedResponse = transformFactory.transform(response);
    return mergeTransformedResponseWithFacets(facetResponses, transformFactory,
      transformedResponse);
  }

  private SearchResponseDTO mergeTransformedResponseWithFacets(
    Map<EnumFacet, SearchResponse<Object>> facetResponses,
    ISearchFactory<SearchResult, SearchResponseDTO> transformFactory,
    SearchResponseDTO transformedResponse) {
    transformedResponse.getFacets().clear();
    for (Entry<EnumFacet, SearchResponse<Object>> entry : facetResponses.entrySet()) {
      SearchResponseDTO transformedFacet = transformFactory.transform(entry.getValue());
      Optional<Facet> facetResponse = transformedFacet.getFacets()
        .stream()
        .filter(Objects::nonNull)
        .filter(f -> f.getFacetElem().equals(entry.getKey().toString())).findFirst();
      facetResponse.ifPresent(facet -> transformedResponse.getFacets().add(facet));
    }
    return transformedResponse;
  }

  private SearchResponse<Object> performRequest(SearchRequest request) {
    SearchResponse<Object> response;
    try {
      if (logger.isDebugEnabled()) {
        logger.debug("Requête exécutée sur le(s) indexe(s) {} : {}", request.index(), request.source());
      }
      // FIXME deprecation search request ES.
      response = serviceGeneral.getReadClient().search(request, null);
    } catch (IOException e) {
      TechnicalException technicalException = new TechnicalException(
        "Problème lors de l'exécution de la recherche", e);
      logger.error(technicalException.getMessage(), technicalException);
      throw technicalException;
    }
    return response;
  }

  private ISearchFactory<SearchResult, SearchResponseDTO> getTransformFactoryFromRequest(
    SearchRequestDTO request) {
    return switch (request.getFond()) {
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
      default -> SearchAllFactory.getInstance();
    };
  }

  private SearchRequest toSearchRequest(final @NotNull RequestItem requestItem) {
    return new SearchRequest.Builder()
      .allowNoIndices(requestItem.header().allowNoIndices())
      .allowPartialSearchResults(requestItem.header().allowPartialSearchResults())
      .ccsMinimizeRoundtrips(requestItem.header().ccsMinimizeRoundtrips())
      .expandWildcards(requestItem.header().expandWildcards())
      .ignoreThrottled(requestItem.header().ignoreThrottled())
      .ignoreUnavailable(requestItem.header().ignoreUnavailable())
      .index(requestItem.header().index())
      .preference(requestItem.header().preference())
      .requestCache(requestItem.header().requestCache())
      .routing(requestItem.header().routing())
      .searchType(requestItem.header().searchType())
      .aggregations(requestItem.body().aggregations())
      .collapse(requestItem.body().collapse())
      .docvalueFields(requestItem.body().docvalueFields())
      .explain(requestItem.body().explain())
      .ext(requestItem.body().ext())
      .fields(requestItem.body().fields())
      .from(requestItem.body().from())
      .highlight(requestItem.body().highlight())
      .indicesBoost(requestItem.body().indicesBoost())
      .knn(requestItem.body().knn())
      .minScore(requestItem.body().minScore())
      .pit(requestItem.body().pit())
      .postFilter(requestItem.body().postFilter())
      .profile(requestItem.body().profile())
      .query(requestItem.body().query())
      .rescore(requestItem.body().rescore())
      .scriptFields(requestItem.body().scriptFields())
      .searchAfter(requestItem.body().searchAfter())
      .seqNoPrimaryTerm(requestItem.body().seqNoPrimaryTerm())
      .size(requestItem.body().size())
      .sort(requestItem.body().sort())
      .source(requestItem.body().source())
      .stats(requestItem.body().stats())
      .storedFields(requestItem.body().storedFields())
      .suggest(requestItem.body().suggest())
      .terminateAfter(requestItem.body().terminateAfter())
      .trackScores(requestItem.body().trackScores())
      .trackTotalHits(requestItem.body().trackTotalHits())
      .timeout(requestItem.body().timeout())
      .version(requestItem.body().version())
      .build();
  }
}
