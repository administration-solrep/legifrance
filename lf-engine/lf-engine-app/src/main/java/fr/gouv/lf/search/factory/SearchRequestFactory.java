package fr.gouv.lf.search.factory;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.builder.all.AllRequestAndQueryBuilder;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.fond.acco.AccoConfiguration;
import fr.gouv.lf.search.fond.all.AllConfiguration;
import fr.gouv.lf.search.fond.cetat.CetatConfiguration;
import fr.gouv.lf.search.fond.circ.CircConfiguration;
import fr.gouv.lf.search.fond.cnil.CnilConfiguration;
import fr.gouv.lf.search.fond.code.CodeDateConfiguration;
import fr.gouv.lf.search.fond.code.CodeStateConfiguration;
import fr.gouv.lf.search.fond.constit.ConstitConfiguration;
import fr.gouv.lf.search.fond.jorf.JorfConfiguration;
import fr.gouv.lf.search.fond.jufi.JufiConfiguration;
import fr.gouv.lf.search.fond.juri.JuriConfiguration;
import fr.gouv.lf.search.fond.kali.KaliConfiguration;
import fr.gouv.lf.search.fond.loda.LodaDateConfiguration;
import fr.gouv.lf.search.fond.loda.LodaStateConfiguration;

import java.util.*;

public class SearchRequestFactory {

  private SearchRequestFactory() {
    throw new IllegalStateException("Utility class");
  }

  public static SearchRequest.Builder createSearchRequestFromRecherche(SearchRequestDTO recherche) {
    SearchAndConfiguration searchAndConfiguration = getSearchAndConfiguration(recherche);
    return searchAndConfiguration.configuration.getRequestAndQueryBuilder()
      .withFond(searchAndConfiguration.recherche).generateSearchRequest();
  }

  /**
   * Crée la requête Elasticsearch pour récupérer les champs et extraits pertinents des textes pour
   * la recherche tous les contenus
   *
   * @param recherche
   *           la recherche demandée par le client (reçue par le controller)
   * @param primaryResponse
   *           la réponse elasticsearch suite à l'exécution de la requête de recherche des
   *           identifiants de documents pour tous les contenus
   * @return la requête à exécuter pour récupérer les informations des documents
   */
  public static SearchRequest createGetFieldAndHighlightRequestForAllFondRecherche(
    SearchRequestDTO recherche, SearchResponse<?> primaryResponse) {
    if (!FondRecherche.ALL.equals(recherche.getFond())) {
      throw new IllegalArgumentException(
        "Cette requête est utilisable uniquement pour une recherche tous les contenus");
    }
    AllConfiguration configuration = new AllConfiguration();
    AllRequestAndQueryBuilder builder = configuration.getRequestAndQueryBuilder();
    builder.withPrimaryResponse(primaryResponse).withFond(recherche.getRecherche());
    return builder.generateSearchRequestForGetFieldsAndHighlights();
  }

  /**
   * Crée une requête Elasticsearch.
   * @param configuration
   * @param searchResponse
   * @return
   */
  public static Optional<SearchRequest> createJoinedRequest(FondConfiguration configuration, SearchResponseDTO searchResponse) {
    return configuration.getJoinedSearchRequest(searchResponse);
  }

  /**
   * Retourne une map(FondConfiguration - liste de requêtes à effectuer pour le document)
   * @param request
   * @param searchresponse
   * @return
   */
  public static Map<FondConfiguration, SearchRequest> getResultsJoinedRequestsSimpleFond(
    SearchRequestDTO request, SearchResponseDTO searchresponse) {
    SearchAndConfiguration searchAndConfiguration = getSearchAndConfiguration(request);

    Map<FondConfiguration, SearchRequest> joinedRequests = new HashMap<>();
    Optional<SearchRequest>joinedRequest = SearchRequestFactory.createJoinedRequest(searchAndConfiguration.configuration,searchresponse);
    joinedRequest.ifPresent(searchRequest -> joinedRequests.put(searchAndConfiguration.configuration, searchRequest));
    return joinedRequests;
  }


  public static BoolQuery.Builder createQueryBuilderFromRecherche(SearchRequestDTO recherche) {
    SearchAndConfiguration searchAndConfiguration = getSearchAndConfiguration(recherche);
    return searchAndConfiguration.configuration.getRequestAndQueryBuilder()
      .withFond(searchAndConfiguration.recherche).generateQuery();
  }

  public static Map<EnumFacet, RequestItem> createFacetSearchRequests(SearchRequestDTO recherche) {

    Map<EnumFacet, RequestItem> returnMap = new HashMap<>();
    SearchRequestDTO searchClone = new SearchRequestDTO();
    searchClone.setFond(recherche.getFond());
    searchClone.setRecherche(new RechercheSpecifiqueDTO());
    searchClone.getRecherche().setChamps(recherche.getRecherche().getChamps());
    searchClone.getRecherche().setFromAdvancedRecherche(recherche.getRecherche().isFromAdvancedRecherche());
    searchClone.getRecherche().setOperateur(recherche.getRecherche().getOperateur());
    SearchAndConfiguration fondAndConfiguration = getSearchAndConfiguration(searchClone);
    for (EnumFacet facet : fondAndConfiguration.configuration.getFacettes()) {
      searchClone.getRecherche()
        .setFiltres(new ArrayList<>(recherche.getRecherche().getFiltres()));
      searchClone.getRecherche().getFiltres()
        .removeIf(filter -> facet.toString().equals(filter.getFacette()));
      returnMap.put(facet, fondAndConfiguration.configuration.getRequestAndQueryBuilder()
        .withFond(fondAndConfiguration.recherche).generateSearchRequest(facet).build());
    }
    return returnMap;
  }

  public static RechercheSpecifiqueDTO getFond(SearchRequestDTO recherche) {
    return getSearchAndConfiguration(recherche).recherche;
  }

  private static class SearchAndConfiguration {

    private final RechercheSpecifiqueDTO recherche;
    private final FondConfiguration configuration;

    public SearchAndConfiguration(RechercheSpecifiqueDTO recherche, FondConfiguration configuration) {
      super();
      this.recherche = recherche;
      this.configuration = configuration;
    }
  }

  private static SearchAndConfiguration getSearchAndConfiguration(SearchRequestDTO recherche) {
    if (recherche.getFond() == null) {
      // TODO modifier quand fond all réadapté
      return new SearchAndConfiguration(new RechercheSpecifiqueDTO(), null);
    }
    FondConfiguration config = null;
    switch (recherche.getFond()) {
      case LODA_ETAT:
        config = new LodaStateConfiguration();
        break;
      case CODE_ETAT:
        config = new CodeStateConfiguration();
        break;
      case LODA_DATE:
        config = new LodaDateConfiguration();
        break;
      case JORF:
        config = new JorfConfiguration();
        break;
      case CODE_DATE:
        config = new CodeDateConfiguration();
        break;
      case CETAT:
        config = new CetatConfiguration();
        break;
      case CIRC:
        config = new CircConfiguration();
        break;
      case JURI:
        config = new JuriConfiguration();
        break;
      case CONSTIT:
        config = new ConstitConfiguration();
        break;
      case KALI:
        config = new KaliConfiguration();
        break;
      case ACCO:
        config = new AccoConfiguration();
        break;
      case CNIL:
        config = new CnilConfiguration();
        break;
      case ALL:
        config = new AllConfiguration();
        break;
      case JUFI:
        config = new JufiConfiguration();
        break;
      default:
        // TODO envoyer AllConfiguration quand adapté
        break;
    }

    return new SearchAndConfiguration(recherche.getRecherche(), config);
  }

  /**
   * Retourne une map d'(id de document - liste de requêtes à effectuer pour le document) pour
   * récupérer les champs et les highlights
   */
  public static Map<String, Map<ResultConfiguration, RequestItem.Builder>> getResultsRequestsAll(
    FondConfiguration configuration, List<String> ids, SearchRequestDTO recherche) {
    return configuration.getRequestAndQueryBuilder()
      .withFond(recherche.getRecherche())
      .setForAllFondsSearch().generateSearchPartRequest(ids);
  }

  /**
   * Retourne une map d'(id de document - liste de requêtes à effectuer pour le document) pour
   * récupérer les champs et les highlights
   */
  public static Map<String, Map<ResultConfiguration, RequestItem.Builder>> getResultsRequestsSimpleFond(
    SearchRequestDTO request, List<String> ids) {
    SearchAndConfiguration searchAndConfiguration = getSearchAndConfiguration(request);
    return searchAndConfiguration.configuration.getRequestAndQueryBuilder()
      .withFond(searchAndConfiguration.recherche).generateSearchPartRequest(ids);
  }

}
