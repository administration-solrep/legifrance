package fr.gouv.lf.engine.factory.list;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FieldAndFormat;
import co.elastic.clients.elasticsearch._types.query_dsl.ZeroTermsQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.facet.ListDebatsParlementairesFacet;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.DebatParlementaireSort;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.engine.api.model.request.list.DebatsParlementairesListRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.service.SortUtil;
import fr.gouv.lf.engine.transformer.ListTransformer;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map.Entry;

/**
 * Classe utilisee pour gerer la construction de la requete de recherche et de
 * la transformation de la reponse ElasticSearch.
 *
 * @author Sopra-Steria.
 *
 */

@Component
public class ListDebatParlementaireFactory {

  private static final Logger LOGGER = LoggerFactory.getLogger(ListDebatParlementaireFactory.class);
  private static final EsIndexEnum[] INDEX_DEBAT = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_DEBAT };
  private static final EsIndexEnum[] INDEX_PDF = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_PDF_METADATA };
  private static final int DEFAUT_PAGE_SIZE = 10;
  private static final String FIELD_ID = "id";
  private static final String FIELD_ATT_DATE = "attachment.date";
  private static final String FIELD_ATT_URL = "attachmentUrl";
  private static final String FIELD_DATE_SEANCE = "dateSeance";
  private static final String FIELD_TYPE_ASS = "typeAssemblee";
  private static final String FIELD_ORIGINE = "origine";
  private static final String FIELD_DATE_PARUTION = "dateParution";
  private static final String FIELD_ATT_CONTENT_LENGTH = "attachment.content_length";
  private static final String DELIMITOR = ">";

  private static final String[] DOC_VALUE_FIELDS = new String[] { FIELD_ID, FIELD_ATT_DATE, FIELD_ATT_URL,
    FIELD_DATE_SEANCE, FIELD_TYPE_ASS, FIELD_ORIGINE, FIELD_DATE_PARUTION, FIELD_ATT_CONTENT_LENGTH };

  // Constructeur prive.
  public ListDebatParlementaireFactory() {

  }

  /**
   * Methode permettant de generer la requete dans l'index
   * {@code data_pdf_metadata}.
   *
   * @param fileName Nom du fichier pdf cible.
   * @return Requete a executer dans l'index {@code data_pdf_metadata}.
   */
  public SearchRequest buildForDebatMetadata(String fileName) {
    SearchRequest.Builder sr = QueryUtil.getInstance().init(INDEX_PDF);
    sr.query(q -> q.matchPhrase(mpq -> mpq
        .field("fileName")
        .query(fileName)
        .zeroTermsQuery(ZeroTermsQuery.None)
        .boost(1.0f)
      )
    );
    return sr.build();
  }

  /**
   * Methode permettant de transformer la reponse faite par ElasticSearch suite a
   * requete dans l'index {@code data_pdf_metadata}.
   *
   * @param sh Resultat de la recherche au format ElasticSearch.
   * @return Reponse transformee et mappee avec l'object {@link PdfMetadata}.
   */
  private PdfMetadata transformForDebatMetadata(Hit<PdfMetadata> sh) {
    try {
      return sh.source();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Methode permettant de generer la requete vers l'index {@code data_debat}.
   *
   * @param request Requete contenant les parametres de recherche.
   * @return Requete ElasticSearch a executer dans l'index {@code data_debat}.
   */
  public SearchRequest.Builder build(DebatsParlementairesListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_DEBAT);

    // Ajout des champs a recuperer.
    searchRequest.docvalueFields(Arrays.stream(DOC_VALUE_FIELDS).map(str -> FieldAndFormat.of(faf -> faf.field(str))).toList());
    searchRequest.source(sc -> sc.fetch(false));

    BoolQuery.Builder query = new BoolQuery.Builder();
    // Ajout des parametres de requete si present(s).
    boolean facetteSearch = true;
    completeQueryWithRequestParameters(query, request, facetteSearch);
    searchRequest.query(query.build()._toQuery());

    // Ajout des parametres de pagination saisis dans le formulaire.
    int pageNumber = request.getPageNumber();
    int pageSize = request.getPageSize();
    QueryUtil.getInstance().buildPagination(searchRequest, pageNumber, pageSize);

    // Ajout des parametres de tri saisis dans le formulaire.
    String sortValue = request.getSortValue();
    if (StringUtils.isNotEmpty(sortValue)) {
      DebatParlementaireSort sort = DebatParlementaireSort.valueOf(sortValue);
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(sort));
    } else {
      // Affichage des resultats par ordre antechronologique (i.e du plus recent au plus ancien).
      QueryUtil.getInstance().buildSort(searchRequest,
        SortUtil.getInstance().buildSort(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_DESC));
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    String secondSortValue = request.getSecondSortValue();
    if(StringUtils.isNotEmpty(sortValue) && StringUtils.isNotEmpty(secondSortValue)) {
      DebatParlementaireSort secondSort = DebatParlementaireSort.valueOf(secondSortValue);
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(secondSort));
    }

    searchRequest.size(pageSize != 0 ? pageSize : DEFAUT_PAGE_SIZE);

    return searchRequest;
  }

  /**
   * Methode permettant de construire la requete ElasticSearch pour recuperer
   * les donnees utilisees pour la facette des types de publications.
   *
   * @return Requete ElasticSearch.
   */
  public SearchRequest.Builder buildForLoadFacet(DebatsParlementairesListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_DEBAT);
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    boolean facetteSearch = false;
    if(request != null){
      completeQueryWithRequestParameters(boolQuery, request,facetteSearch);
    }
    searchRequest.size(0);
    searchRequest.query(boolQuery.build()._toQuery());
    searchRequest.aggregations(
      ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName(),
      a -> a.terms(ta -> ta
        .field(FIELD_TYPE_ASS)
        .shardMinDocCount(0L)
        .showTermDocCountError(false)
        .size(10)
        .minDocCount(1)
      )
    );

    return searchRequest;
  }

  /**
   * Methode permettant de construire la facette a partir des resultats fournis par ElasticSearch.
   *
   * @param esReloadFacetTypePublicationResponse Reponse ES contenant les stats selon le type de publication.
   * @param transformedResponse Reponse ES contenant les debats parlementaires.
   */
  public void loadFullFacet(SearchResponse<Debat> esReloadFacetTypePublicationResponse,
                            DebatsParlementairesListResponse transformedResponse) {
    if (esReloadFacetTypePublicationResponse.aggregations() != null) {
      Aggregate aggTypePublication = esReloadFacetTypePublicationResponse.aggregations()
        .get(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName());
      if (aggTypePublication != null) {
        Facet typePublicationFacet = AbstractSearchFactory.createFacet(aggTypePublication,
          ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getField(), null);
        transformedResponse.setTypePublicationFacet(typePublicationFacet);
      }
    }
  }

  /**
   * Methode permettant de completer la requete avec les parametres fournis par le formulaire de recherche.
   *
   * @param query Requete a executer dans ElasticSearch.
   * @param request Parametres fournis par le formulaire de recherche.
   */
  private void completeQueryWithRequestParameters(BoolQuery.Builder query, DebatsParlementairesListRequest request, boolean facetteSearch) {
    // Si periode de publication choisie => recherche specifique.
    String periodePublication = request.getDateParution();
    if (StringUtils.isNotBlank(periodePublication)) {
      String[] arrayPeriodePublication = periodePublication.split(DELIMITOR);
      int arrayPeriodePublicationSize = arrayPeriodePublication.length;
      if (arrayPeriodePublicationSize == 1) {
        // Saisie d'une date.
        query.must(mq -> mq.bool(bq -> bq
          .should(sq -> sq.term(tq -> tq.field(FIELD_DATE_SEANCE).value(convertDate(periodePublication))))
          .minimumShouldMatch("1"))
        );
      } else if (arrayPeriodePublicationSize > 1) {
        // Saisie d'une periode.
        String inferiorDate = convertDate(arrayPeriodePublication[0]);
        String superiorDate = convertDate(arrayPeriodePublication[1]);
        query.must(mq -> mq.bool(bq -> bq
          .should(sq -> sq.range(rq -> rq.date(drq -> drq
            .field(FIELD_DATE_SEANCE)
            .gte(inferiorDate)
            .lte(superiorDate)
          )))
          .minimumShouldMatch("1"))
        );
      }
    }

    // Si des types de publications sont sélectionnés (1 ou N) => recherche spécifique.
    if(facetteSearch) {
      List<String> typesPublications = request.getTypesPublication();
      if (!typesPublications.isEmpty()) {
        int sizeOfLstTypes = typesPublications.size();
        query.must(QueryUtil.getInstance()
          .buildShouldTermsQuery(typesPublications.toArray(new String[sizeOfLstTypes]), FIELD_TYPE_ASS).build()._toQuery());
      }
    }

  }

  /**
   * Methode permettant de convertir une date.
   *
   * @param inputDateStr Date au format {@code String}.
   * @return La date au format {@code yyyy-MM-dd'T'HH:mm:ss.SSSZ}.
   */
  private String convertDate(String inputDateStr) {
    String computedDate = StringUtils.EMPTY;
    if (StringUtils.isNotEmpty(inputDateStr)) {
      String chosenDate = inputDateStr.replaceAll("\\s+", "");
      DateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
      Date date;
      try {
        date = sdf.parse(chosenDate);
        computedDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").format(date).replaceAll("([+]{1})([0])([0-9]{3})", "+0000");
      } catch (ParseException e) {
        LOGGER.error("Une erreur est survenue lors de la conversion de la date {} : ", inputDateStr, e);
      }
    }
    return computedDate;
  }

  /**
   * Methode permettant de transformer la reponse faite par ElasticSearch suite a la requete dans l'index {@code data_debat}.
   *
   * @param esResponse Reponse ElasticSearch.
   * @return Reponse mappee au format {@code DebatsParlementairesListResponse}.
   */
  public DebatsParlementairesListResponse transform(SearchResponse<Debat> esResponse, List<String> pdfFileNames) {
    DebatsParlementairesListResponse response = new DebatsParlementairesListResponse();
    List<Debat> results = new ArrayList<>();
    for (Hit<Debat> sh : esResponse.hits().hits()) {
      Debat debat = ListTransformer.transformDebatParlementaireResult(sh);
      if (debat != null) {
        results.add(debat);
        pdfFileNames.add(debat.getAttachmentUrl());
      }
    }

    if (esResponse.aggregations() != null) {
      for (Entry<String, Aggregate> agg : esResponse.aggregations().entrySet()) {
        if (agg.getKey().equals(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName())) {
          Facet typePublicationFacet = AbstractSearchFactory.createFacet(agg.getValue(),
            ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getField(), null);
          response.setTypePublicationFacet(typePublicationFacet);
        }
      }
    }

    response.setResults(results);
    response.setExecutionTime(esResponse.took());
    response.setTotalResultNumber(esResponse.hits().total().value());

    return response;
  }

  /**
   * Methode permettant de mettre a jour les debats parlementaires avec la taille respective de leur fichier PDF.
   *
   * @param esResponse Reponse cote ElasticSearch contenant la veritable taille du PDF du débat parlementaire.
   * @param debat Debat parlementaire cible.
   * @return Une liste des debats parlementaires mise a jour.
   */
  public List<Debat> updateListOfResults(SearchResponse<PdfMetadata> esResponse, Debat debat, List<Debat> updatedItems) {
    if (esResponse.hits() != null && esResponse.hits().hits() != null) {
      for (Hit<PdfMetadata> sh : esResponse.hits().hits()) {
        PdfMetadata pdfMetadata = transformForDebatMetadata(sh);
        if(pdfMetadata != null) {
          String displaySize = pdfMetadata.getDisplaySize();
          debat.setDisplaySize(StringUtils.isNotEmpty(displaySize) ? displaySize : null);
          String pathToFile = pdfMetadata.getPathToFile();
          debat.setPathToFile(StringUtils.isNotEmpty(pathToFile) ? pathToFile : null);
          updatedItems.add(debat);
        }
      }
    }
    return updatedItems;
  }

}
