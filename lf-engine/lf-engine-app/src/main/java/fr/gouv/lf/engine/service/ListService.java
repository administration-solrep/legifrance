package fr.gouv.lf.engine.service;

import co.elastic.clients.elasticsearch._types.Time;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.commons.impl.model.bodmr.Bodmr;
import fr.gouv.lf.commons.impl.model.da.DocumentAdministratif;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.dl.Legislature;
import fr.gouv.lf.commons.impl.model.index.IndexMetadata;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.request.list.*;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccAndTextListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.GlobalBoccListRequest;
import fr.gouv.lf.engine.api.model.response.ElasticData;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.*;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.engine.factory.list.*;
import fr.gouv.lf.engine.factory.list.bocc.ListBoccAndTextsFactory;
import fr.gouv.lf.engine.factory.list.bocc.ListBoccFactory;
import fr.gouv.lf.engine.factory.list.bocc.ListBoccTextsFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Map.Entry;

@Service
public class ListService<T> extends ElasticService {

  @Autowired
  protected ListPdfFactory listPdfFactory;

  @Autowired
  protected ListDebatParlementaireFactory listDebatParlementaireFactory;

  @Autowired
  protected ListDocsAdminsFactory listDocsAdminsFactory;

  @Autowired
  protected ListQuestionsEcritesParlementairesFactory listQuestionsEcritesParlementairesFactory;

  @Autowired
  protected ListBoccAndTextsFactory listBoccAndTextsFactory;

  @Autowired
  protected ListBoccFactory listBoccFactory;

  @Autowired
  protected ListBoccTextsFactory listBoccTextsFactory;

  @Autowired
  protected ListBodmrFactory listBodmrFactory;

  public CodeListResponse listCode(CodeListRequest request) {
    List<String> pdfFileNames = new ArrayList<>();
    int originalPageSize = request.getPageSize();
    // Recuperation de la liste des codes.
    SearchRequest searchRequestCodes = ListCodeFactory.getInstance().build(request, originalPageSize);
    SearchResponse<CodeListResult> response = serviceGeneral.executeSearch(searchRequestCodes, CodeListResult.class);
    CodeListResponse transform = ListCodeFactory.getInstance().transform(response, pdfFileNames);
    // Calcul des aggregations, sans filtrage sur l'etat juridique des codes.
    CodeListRequest copyRequestForAggs = request.copy();
    copyRequestForAggs.getStates().clear();
    copyRequestForAggs.setPageSize(0);
    SearchRequest aggsRequest = ListCodeFactory.getInstance().build(copyRequestForAggs, originalPageSize);
    SearchResponse<CodeListResult> aggsResponse = serviceGeneral.executeSearch(aggsRequest, CodeListResult.class);
    CodeListResponse transformedAggsResponse = ListCodeFactory.getInstance().transform(aggsResponse, null);
    transform.setStates(transformedAggsResponse.getStates());
    transform.setCodeNames(transformedAggsResponse.getCodeNames());

    // Recuperation des metadonnes des PDFs associees.
    List<CodeListResult> results = transform.getResults();
    if (!results.isEmpty()) {
      transform = listPdfFactory.associateCodesListAndPdfs(transform,
        extratPdfMetadatas(pdfFileNames, results.size()));
    }
    return transform;
  }

  public LODAListResponse listLODA(LODAListRequest request) {
    // Recuperation des resultats.
    SearchRequest searchRequest = ListLODAFactory.getInstance().build(request);
    SearchResponse<LODAListResult> response = serviceGeneral.executeSearch(searchRequest, LODAListResult.class);
    LODAListResponse transform = ListLODAFactory.getInstance().transform(response);

    // Calcul des facettes.
    transform.setLegalStatus(computeLodaFacet(request, LawDecreeFacet.TEXT_LEGAL_STATUS));
    transform.setNatures(computeLodaFacet(request, LawDecreeFacet.NATURE));

    return transform;
  }

  private Facet computeLodaFacet(LODAListRequest request, LawDecreeFacet lawDecreeFacet) {
    LODAListRequest argsRequest = request.copy();
    if (LawDecreeFacet.NATURE.equals(lawDecreeFacet)) {
      argsRequest.getNatures().clear();
    } else if (LawDecreeFacet.TEXT_LEGAL_STATUS.equals(lawDecreeFacet)) {
      argsRequest.getLegalStatus().clear();
    }
    argsRequest.setPageSize(0);
    SearchRequest aggSearchRequest = ListLODAFactory.getInstance().build(argsRequest);
    SearchResponse<LODAListResult> aggSearchResponse = serviceGeneral.executeSearch(aggSearchRequest, LODAListResult.class);
    LODAListResponse transformedAggResponse = ListLODAFactory.getInstance().transform(aggSearchResponse);
    if (LawDecreeFacet.NATURE.equals(lawDecreeFacet) && transformedAggResponse.getNatures() != null) {
      return transformedAggResponse.getNatures();
    } else if (LawDecreeFacet.TEXT_LEGAL_STATUS.equals(lawDecreeFacet) && transformedAggResponse.getLegalStatus() != null) {
      return transformedAggResponse.getLegalStatus();
    }
    return null;
  }

  public List<ElasticData> getInfoOnAllIndex() {

    List<ElasticData> lstData = new ArrayList<>();

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(
      new EsIndexEnum[] { EsIndexEnum.INDEXES_METADATA });
    searchRequest.query(MatchAllQuery.of(m -> m)._toQuery());
    searchRequest.size(100);

    SearchResponse<IndexMetadata> response = serviceGeneral.executeSearch(searchRequest.build(), IndexMetadata.class);
    List<Hit<IndexMetadata>> searchHits = response.hits().hits();
    if (searchHits != null) {

      for (Hit<IndexMetadata> hit : searchHits) {
        IndexMetadata im = hit.source();
        ElasticData data = new ElasticData();
        data.setIndexName(im.getId());
        data.setLastIndex(im.getLastInsertionDate());
        data.setUsage(im.getDescription());
        lstData.add(data);
      }
    }

    for (ElasticData data : lstData) {
      String indexName = data.getIndexName();
      EsIndexEnum esIndexEnum = Arrays.stream(EsIndexEnum.values())
        .filter(e -> e.getName().equals(indexName)).findFirst().orElse(null);
      if (esIndexEnum != null) {
        long count = serviceGeneral.count(esIndexEnum, MatchAllQuery.of(m -> m)._toQuery());
        data.setNbDoc(count);
      } else {
        data.setNbDoc(0);
      }
    }

    return lstData;
  }

  public ConventionsListResponse listConventions(ConventionsListRequest request) {
    List<String> pdfFileNames = new ArrayList<>();
    // Main query
    SearchRequest searchRequest = ListConventionsFactory.getInstance().build(request);
    SearchResponse<ConventionsListResponse> response = serviceGeneral.executeSearch(searchRequest, ConventionsListResponse.class);
    ConventionsListResponse transform = ListConventionsFactory.getInstance().transform(response, pdfFileNames);

    // Calcul des facettes.
    ConventionsListRequest copyRequestForAggs = request.copy();
    copyRequestForAggs.getLegalStatus().clear();
    copyRequestForAggs.getKeyWords().clear();
    copyRequestForAggs.setPageSize(0);
    SearchRequest aggsRequest = ListConventionsFactory.getInstance().build(copyRequestForAggs);
    SearchResponse<ConventionsListResponse> aggsResponse = serviceGeneral.executeSearch(aggsRequest, ConventionsListResponse.class);
    ConventionsListResponse transformAggsResponse = ListConventionsFactory.getInstance()
      .transform(aggsResponse, null);
    transform.setLegalStatus(transformAggsResponse.getLegalStatus());
    transform.setMoteCles(transformAggsResponse.getMoteCles());

    // Recuperation des metadonnes des PDFs associees.
    List<ConventionsListResult> results = transform.getResults();
    if (!pdfFileNames.isEmpty() && !results.isEmpty()) {
      transform = listPdfFactory.associateKaliListAndPdfs(transform, extratPdfMetadatas(pdfFileNames, results.size()));
    }

    return transform;
  }

  /**
   * Methode permettant l'extraction des metadonnees des PDFs associes aux documents ES :
   * <li>Recherche dans l'index {@code data_pdf_metadata} des PDFs a partir d'une terms query,</li>
   * <li>Exécution de cette requete,</li>
   * <li>Construction de chaque hit de reponse sous forme d'un objet {@code PdfMetadata} et ajout a la liste de retour.</li>
   *
   * @param pdfFileNames Liste de noms de fichiers PDF associes.
   * @param numberOfResults Nombre de resultats issus de la recherche dans ES.
   * @return
   */
  private List<PdfMetadata> extratPdfMetadatas(List<String> pdfFileNames, int numberOfResults) {
    // Construction de la terms query contenant les PDFs a rechercher.
    SearchRequest searchRequestPdf = listPdfFactory.build(pdfFileNames, numberOfResults);
    // Execution de la requete cote ES.
    SearchResponse<PdfMetadata> searchResponsePdf = this.serviceGeneral.executeSearch(searchRequestPdf, PdfMetadata.class);
    // Construction des objets lies aux metadonnees des PDFs associes aux documents
    List<PdfMetadata> pdfMetadatas = listPdfFactory.transform(searchResponsePdf);
    return pdfMetadatas;
  }

  public DocsAdminsListResponse listDocsAdmins(DocsAdminsListRequest request) {
    // Main query
    SearchRequest.Builder searchRequest = listDocsAdminsFactory.build(request);
    SearchResponse<DocumentAdministratif> response = serviceGeneral.executeSearch(searchRequest.build(), DocumentAdministratif.class);
    DocsAdminsListResponse transform = listDocsAdminsFactory.transform(response);

    // Années
    DocsAdminsListRequest yearRequest = new DocsAdminsListRequest();
    SearchRequest.Builder searchRequestYear = listDocsAdminsFactory.build(yearRequest);
    searchRequestYear.size(0);
    SearchResponse<DocumentAdministratif> responseYear = serviceGeneral.executeSearch(searchRequestYear.build(), DocumentAdministratif.class);
    DocsAdminsListResponse transformYear = listDocsAdminsFactory.transform(responseYear);

    transform.setYears(transformYear.getYears());

    return transform;
  }

  public LegislaturesListResponse listLegislatures() {
    SearchRequest searchRequest = ListLegislatureFactory.getInstance().build();
    SearchResponse<Legislature> response = serviceGeneral.executeSearch(searchRequest, Legislature.class);
    return ListLegislatureFactory.getInstance().transform(response);
  }

  public DossiersLegislatifsListResponse listDossiersLegislatifs(DossiersLegislatifsRequest request) {
    SearchRequest.Builder searchRequest = ListDossierLegislatifFactory.getInstance().build(request);
    searchRequest.scroll(Time.of(t -> t.time("60000ms")));
    ResponseBody<DossierLegislatif> response = serviceGeneral.executeSearch(searchRequest.build(), DossierLegislatif.class);

    DossiersLegislatifsListResponse resp = new DossiersLegislatifsListResponse();
    do {
      DossiersLegislatifsListResponse currentResp = ListDossierLegislatifFactory.getInstance().transform(response);

      resp.setExecutionTime(resp.getExecutionTime() + currentResp.getExecutionTime());
      if (resp.getLegislature() == null) {
        resp.setLegislature(currentResp.getLegislature());
      }
      resp.getDossiersLegislatifs().addAll(currentResp.getDossiersLegislatifs());

      response = serviceGeneral.executeScroll(response, DossierLegislatif.class);
    } while (!response.hits().hits().isEmpty());

    // Récupération des infos de légilature
    // Cas de dossier legislatif du type demandé
    if (resp.getLegislature() == null) {
      SearchRequest searchRequestLegislatures = ListLegislatureFactory.getInstance().build();
      SearchResponse<Legislature> responseLegislatures = serviceGeneral.executeSearch(searchRequestLegislatures, Legislature.class);
      LegislaturesListResponse legislatures = ListLegislatureFactory.getInstance().transform(responseLegislatures);
      Legislature legislature = legislatures.getLegislatures().stream()
        .filter(l -> l.getId().equals(String.valueOf(request.getLegislatureId())))
        .findFirst().orElse(null);
      resp.setLegislature(legislature);
    }

    return resp;
  }

  /**
   * Methode permettant :
   * <li>D'effectuer une premiere recherche des debats dans l'index {@code data_debat}.</li>
   * <li>Pour chacun de ces debats, recherche dans l'index {@code data_pdf_metadata} de la taille d'affichage du pdf, à partir de l'id.</li>
   *
   * @param request Requete avec les parametres de recherche.
   * @return Liste de debats parlementaires avec leurs tailles d'affichages propres.
   */
  public DebatsParlementairesListResponse listDebatsParlementaires(DebatsParlementairesListRequest request) {
    List<String> pdfFileNames = new ArrayList<>();
    // Constitution de la requete de recherches des debats.
    SearchRequest.Builder searchRequestDebat = listDebatParlementaireFactory.build(request);

    // Execution de la requete dans ElasticSearch.
    SearchResponse<Debat> esResponse = this.serviceGeneral.executeSearch(searchRequestDebat.build(), Debat.class);

    // Transformation de la reponse.
    DebatsParlementairesListResponse transformedResponse = listDebatParlementaireFactory.transform(esResponse, pdfFileNames);

    // Chargement de la facette "type de publication".
    SearchResponse<Debat> esReloadFacetTypePublicationResponse = this.serviceGeneral.executeSearch(listDebatParlementaireFactory.buildForLoadFacet(request).build(), Debat.class);
    listDebatParlementaireFactory.loadFullFacet(esReloadFacetTypePublicationResponse, transformedResponse);

    // Recuperation des fichiers PDF associes.
    List<Debat> results = transformedResponse.getResults();
    if (!pdfFileNames.isEmpty() && !results.isEmpty()) {
      transformedResponse = listPdfFactory.associateDebatsListAndPdfs(transformedResponse,
        extratPdfMetadatas(pdfFileNames, results.size()));
    }
    return transformedResponse;
  }

  /**
   * Methode permettant :
   * <li>D'effectuer une premiere recherche des debats dans l'index {@code data_questions_ecrites}.</li>
   * <li>De charger la facette de type de parlement.</li>
   * <li>Pour chacun de ces questions ecrites, recherche dans l'index {@code data_pdf_metadata} de la taille d'affichage du pdf, à partir de l'id.</li>
   *
   * @param request Requete avec les parametres de recherche.
   * @return Liste de debats parlementaires avec leurs tailles d'affichages propres.
   */
  public QuestionsEcritesParlementairesListResponse listQuestionsEcrites(QuestionsEcritesParlementairesListRequest request) {
    List<String> pdfFileNames = new ArrayList<>();
    // Constitution de la requete de recherche des questions ecrites parlementaires.
    SearchRequest searchQuestionsEcrites = listQuestionsEcritesParlementairesFactory.build(request);

    // Execution de la requete dans ElasticSearch.
    SearchResponse<EsQuestionsEcritesParlementaires> esResponse = this.serviceGeneral.executeSearch(searchQuestionsEcrites, EsQuestionsEcritesParlementaires.class);

    // Transformation de la reponse.
    QuestionsEcritesParlementairesListResponse transformedResponse = listQuestionsEcritesParlementairesFactory.transform(esResponse, pdfFileNames);

    // Chargement de la facette "type de parlement".
    SearchResponse<EsQuestionsEcritesParlementaires> esReloadFacetTypeParlementResponse = this.serviceGeneral.executeSearch(listQuestionsEcritesParlementairesFactory.buildForLoadFacet(request), EsQuestionsEcritesParlementaires.class);
    listQuestionsEcritesParlementairesFactory.loadFullFacet(esReloadFacetTypeParlementResponse, transformedResponse);

    List<EsQuestionsEcritesParlementaires> results = transformedResponse.getResults();
    // Recherche de la taille d'affichage de chaque question ecrite parlementaire dans l'index data_pdf_metadata.
    if (!pdfFileNames.isEmpty() && !results.isEmpty()) {
      transformedResponse = listPdfFactory.associateQuestionsEcritesListAndPdfs(transformedResponse,
        extratPdfMetadatas(pdfFileNames, results.size()));
    }
    return transformedResponse;
  }

  /**
   * Methode permettant de recuperer une liste de BOCC unitaires :
   * <li>Construction et execution d'une requete</li>
   * <li>Pour chaque resultat, recherche dans l'index ${code data_pdf_metadata} afin de rechercher
   * les metadonnees.</li>
   *
   * @param request Requete {@link GlobalBoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC globaux.
   */
  public BoccGlobalListResponse listBocc(GlobalBoccListRequest request) {
    List<String> pdfFileNames = new ArrayList<>();
    // Construction de la requete.
    SearchRequest searchRequest = listBoccFactory.build(request);
    // Recuperation de la reponse ElasticSearch.
    SearchResponse<EsParutionBocc> searchResponse = this.serviceGeneral.executeSearch(searchRequest, EsParutionBocc.class);
    // Transformation de la reponse.
    BoccGlobalListResponse transformedResponse = listBoccFactory.transform(searchResponse, pdfFileNames);
    // Recuperation des donnees des PDFs associes.
    List<EsParutionBocc> results = transformedResponse.getResults();
    if (!pdfFileNames.isEmpty() && !results.isEmpty()) {
      transformedResponse = listPdfFactory.associateBoccsGlobalAndPdfs(transformedResponse,
        extratPdfMetadatas(pdfFileNames, results.size()));
    }
    return transformedResponse;
  }


  /**
   * Methode permettant de recuperer une liste de BOCC unitaires :
   * <li>Construction et execution d'une requete</li>
   * <li>Pour chaque resultat, recherche dans l'index ${code data_pdf_metadata} afin de rechercher
   * les metadonnees.</li>
   *
   * @param request Requete {@link GlobalBoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC globaux.
   */
  public BoccGlobalListResponse listBoccAndTexts(BoccAndTextListRequest request) {
    List<String> boccPdfFileNames = new ArrayList<>();
    List<String> textsPdfFileNames = new ArrayList<>();
    // Construction de la requete.
    SearchRequest searchRequest = listBoccAndTextsFactory.build(request);
    // Recuperation de la reponse ElasticSearch.
    SearchResponse<EsParutionBocc> searchResponse = this.serviceGeneral.executeSearch(searchRequest, EsParutionBocc.class);
    // Transformation de la reponse.
    BoccGlobalListResponse transformedResponse = listBoccAndTextsFactory.transform(searchResponse, boccPdfFileNames, textsPdfFileNames);
    // Recuperation des donnees des PDFs associes.
    List<EsParutionBocc> results = transformedResponse.getResults();
    if (!results.isEmpty()) {
      transformedResponse = listPdfFactory.associatePdfsToBoccAndTexts(transformedResponse,
        extratPdfMetadatas(boccPdfFileNames, results.size()),extratPdfMetadatas(textsPdfFileNames, textsPdfFileNames.size()));
    }
    return transformedResponse;
  }



  /**
   * Methode permettant de recuperer une liste de BOCC unitaires :
   * <li>Construction et execution d'une requete specifique, selon si on est dans le cas d'une recherche
   * sans parametres (IDCCs ou emetteur)</li>
   * <li>Pour chaque resultat, recherche dans l'index ${code data_pdf_metadata} afin de rechercher
   * les metadonnees.</li>
   *
   * @param request Requete {@link BoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC unitaires.
   */
  public BoccTextsListResponse listBoccTexts(BoccListRequest request) {
    List<String> pdfFileNames = new ArrayList<>();
    boolean isFirstSearch = CollectionUtils.isEmpty(request.getDepartments()) && CollectionUtils.isEmpty(request.getIdccs()) && StringUtils.isBlank(request.getTitre());
    // Construction de la requete.
    SearchRequest searchRequest = listBoccTextsFactory.build(request, isFirstSearch);
    // Recuperation de la reponse ElasticSearch.
    SearchResponse<EsParutionBocc> searchResponse = this.serviceGeneral.executeSearch(searchRequest, EsParutionBocc.class);
    // Transformation de la reponse.
    BoccTextsListResponse transformedResponse = listBoccTextsFactory.transform(searchResponse, isFirstSearch, pdfFileNames);
    List<EsTextBocc> texts = transformedResponse.getTexts();
    if(!texts.isEmpty() && !pdfFileNames.isEmpty()) {
      transformedResponse = listPdfFactory.associateBoccTextsAndPdfs(transformedResponse,
        extratPdfMetadatas(pdfFileNames, texts.size()));
    }
    // Calcul des facettes du fonds BOCC.
    Map<String, SearchRequest> searchRequestsFacets = listBoccTextsFactory.buildMapForFacetsRequests(request, isFirstSearch);
    Map<String, SearchResponse<EsTextBocc>> searchResponsesFacets = new HashMap<>();
    for(Entry<String, SearchRequest> entry : searchRequestsFacets.entrySet()) {
      SearchResponse<EsTextBocc> searchResponseFacet = this.serviceGeneral.executeSearch(entry.getValue(), EsTextBocc.class);
      if(searchResponseFacet != null) {
        searchResponsesFacets.put(entry.getKey(), searchResponseFacet);
      }
    }
    return listBoccTextsFactory.addFacetsToTransformedResponse(transformedResponse, request, searchResponsesFacets);
  }

  public BodmrListResponse listBodmr(BodmrListRequest request) {

    List<String> pdfFileNames = new ArrayList<>();

    // Main query
    SearchRequest.Builder searchRequest = listBodmrFactory.build(request);
    SearchResponse<Bodmr> response = serviceGeneral.executeSearch(searchRequest.build(), Bodmr.class);
    BodmrListResponse transform = listBodmrFactory.transform(response, pdfFileNames);

    List<Bodmr> results = transform.getResults();

    // Recherche de la taille d'affichage de chaque bodmr dans l'index data_pdf_metadata.
    if (!pdfFileNames.isEmpty() && !results.isEmpty()) {
      List<PdfMetadata> pdfMetadata = extratPdfMetadatas(pdfFileNames, results.size());
      transform = listPdfFactory.associateBodmrListAndPdfs(transform,pdfMetadata);
      transform.setPdfMetadatas(pdfMetadata);
    }

    // Années
    BodmrListRequest yearRequest = new BodmrListRequest();
    SearchRequest.Builder searchRequestYear = listBodmrFactory.build(yearRequest);
    searchRequestYear.size(0);
    SearchResponse<Bodmr> responseYear = serviceGeneral.executeSearch(searchRequestYear.build(), Bodmr.class);
    BodmrListResponse transformYear = listBodmrFactory.transform(responseYear);

    transform.setYears(transformYear.getYears());

    return transform;
  }

}
