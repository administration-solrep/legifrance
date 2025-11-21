package fr.gouv.lf.engine.factory.list;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FieldAndFormat;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchPhraseQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.ZeroTermsQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.facet.ListQuestionEcriteParlementaireFacet;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.QuestionParlementaireSort;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.request.list.QuestionsEcritesParlementairesListRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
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

/**
 * Classe utilisee pour gerer la construction de la requete et la transformation de la reponse ElasticSearch
 * dans le cadre des questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 *
 */

@Component
public class ListQuestionsEcritesParlementairesFactory {

  private static final Logger LOGGER = LoggerFactory.getLogger(ListQuestionsEcritesParlementairesFactory.class);
  private static final EsIndexEnum[] INDEX_QUESTIONS_ECRITES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_QUESTIONS_ECRITES };
  private static final EsIndexEnum[] INDEX_PDF = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_PDF_METADATA };
  private static final String ES_FIELD_SOURCE = "emetteur";
  private static final String ES_FIELD_NUM_JO = "numeroParution";
  private static final String ES_FIELD_DATE_JO = "dateParution";
  private static final String ES_FIELD_PDF_NAME = "pdfName";
  private static final String ES_FIELD_FILE_NAME = "fileName";
  private static final String DATE_ORIGIN_PATTERN = "dd/MM/yyyy";
  private static final String DATE_TARGET_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
  private static final String[] DOC_VALUE_FIELDS = new String[] { ES_FIELD_SOURCE, ES_FIELD_NUM_JO, ES_FIELD_DATE_JO, ES_FIELD_PDF_NAME };

  // Constructeur prive.
  public ListQuestionsEcritesParlementairesFactory() {
  }


  /**
   * Methode permettant de construire une requete effectuant la recherche de questions ecrites parlementaires
   * dans l'index {@code data_questions_ecrites} a partir des parametres de recherche fixes par l'utilisateur :
   * <li>La periode de publication</li>
   * <li>Le type de parlements (AN, SENAT)</li>
   *
   * @param request Requete contenant les parametres de recherche.
   * @return Une requete effectuant la recherche de questions ecrites parlementaires dans l'index {@code data_questions_ecrites}
   */
  public SearchRequest build(QuestionsEcritesParlementairesListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_QUESTIONS_ECRITES);

    // Ajout des champs a recuperer.
    searchRequest.docvalueFields(Arrays.stream(DOC_VALUE_FIELDS)
      .map(str -> FieldAndFormat.of(faf -> faf.field(str)))
      .toList()
    );
    searchRequest.source(sc -> sc.fetch(false));

    BoolQuery.Builder query = new BoolQuery.Builder();

    // Ajout de criteres supplementaires (periode de publication ou type(s) de parlement si presents).
    boolean facetteSearch = true;
    addCriterias(query, request, facetteSearch);
    searchRequest.query(query.build()._toQuery());

    // Ajout des parametres de pagination saisis dans le formulaire.
    int pageNumber = request.getPageNumber();
    int pageSize = request.getPageSize();
    QueryUtil.getInstance().buildPagination(searchRequest, pageNumber, pageSize);

    // Ajout des parametres de tri saisis dans le formulaire.
    String sortValue = request.getSortValue();
    if (StringUtils.isNotEmpty(sortValue)) {
      QuestionParlementaireSort sort = QuestionParlementaireSort.valueOf(sortValue);
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(sort));
    } else {
      // Affichage des resultats par ordre antechronologique (i.e du plus recent au
      // plus ancien).
      QueryUtil.getInstance().buildSort(searchRequest,
        SortUtil.getInstance().buildSort(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_DESC));
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    String secondSortValue = request.getSecondSortValue();
    if(StringUtils.isNotEmpty(sortValue) && StringUtils.isNotEmpty(secondSortValue)) {
      QuestionParlementaireSort secondSort = QuestionParlementaireSort.valueOf(secondSortValue);
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(secondSort));
    }

    // Ajout du nombre de resultats par page (10 par defaut).
    searchRequest.size(pageSize != 0 ? pageSize : 10);

    return searchRequest.build();
  }

  /**
   * Methode permettant de contruire la requete qui calcul la facette des types de parlements
   * via une aggregation.
   *
   * @return La requete qui calcule la facette des types de parlements
   */
  public SearchRequest buildForLoadFacet(QuestionsEcritesParlementairesListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_QUESTIONS_ECRITES);
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    boolean facetteSearch = false;
    if(request != null){
      addCriterias(boolQuery,request,facetteSearch);
    }

    searchRequest.size(0);
    searchRequest.query(boolQuery.build()._toQuery());
    searchRequest.aggregations(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName(),
      a -> a
        .terms(t -> t
          .field(ES_FIELD_SOURCE)
          .size(10)
          .minDocCount(1)
          .shardMinDocCount(0L)
          .showTermDocCountError(false))
    );
    return searchRequest.build();
  }

  /**
   * Methode permettant de calculer la facette des types de parlements a partir de la
   * reponse fournie par ElasticSearch.
   *
   * @param esReloadFacetTypeParlementResponse Reponse fournie par ElasticSearch.
   * @param transformedResponse Reponse contenant les questions ecrites parlementaires, a laquelle
   * on ajoute la facette.
   */
  public void loadFullFacet(SearchResponse<EsQuestionsEcritesParlementaires> esReloadFacetTypeParlementResponse, QuestionsEcritesParlementairesListResponse transformedResponse) {
    if(esReloadFacetTypeParlementResponse.aggregations() != null) {
      String aggregationName = ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName();
      Aggregate aggTypesParlement = esReloadFacetTypeParlementResponse.aggregations().get(aggregationName);
      computeFacet(aggregationName, aggTypesParlement, transformedResponse);
    }
  }

  /**
   * Methode permettant de rechercher les donnees d'un PDF cible dans l'index {@code data_pdf_metadata} a partir de son nom.
   *
   * @param fileName Nom du fichier PDF cible.
   * @return Requete a executer sur l'index {@code data_pdf_metadata}.
   */
  public SearchRequest buildForPdfAttachment(String fileName) {
    SearchRequest.Builder sr = QueryUtil.getInstance().init(INDEX_PDF);
    sr.query(MatchPhraseQuery.of(mpq -> mpq
      .field(ES_FIELD_FILE_NAME)
      .query(fileName)
      .zeroTermsQuery(ZeroTermsQuery.None)
      .boost(1.0f)
    )._toQuery());
    return sr.build();
  }

  /**
   * Methode permettant de transformer la reponse faite par ElasticSearch.
   *
   * @param esResponse Reponse faite par ElasticSearch.
   * @return Reponse transformee avec l'objet {@link QuestionsEcritesParlementairesListResponse}.
   */
  public QuestionsEcritesParlementairesListResponse transform(SearchResponse<EsQuestionsEcritesParlementaires> esResponse, List<String> pdfFileNames) {
    QuestionsEcritesParlementairesListResponse response = new QuestionsEcritesParlementairesListResponse();
    List<EsQuestionsEcritesParlementaires> results = new ArrayList<>();

    if (esResponse.hits() != null && esResponse.hits().hits() != null) {
      for (Hit<EsQuestionsEcritesParlementaires> sh : esResponse.hits().hits()) {
        // Pour chaque resultat, transformation avec l'objet dedie.
        EsQuestionsEcritesParlementaires esQE = ListTransformer.transformQuestionEcriteResult(sh);
        if(esQE != null) {
          pdfFileNames.add(esQE.getPdfName());
          results.add(esQE);
        }
      }
    }

    // Calcul des facettes pour chaque aggregation presente.
    if (esResponse.aggregations() != null) {
      esResponse.aggregations().forEach((name, agg) -> computeFacet(name, agg, response));
    }

    // Ajout de parametres supplementaires qui seront utilises par la vue Thymeleaf.
    response.setResults(results);
    response.setExecutionTime(esResponse.took());
    response.setTotalResultNumber(esResponse.hits().total().value());

    return response;
  }

  /**
   * Methode permettant de mettre a jour les questions ecrites parlementaires avec la taille respective de leur fichier PDF.
   *
   * @param esResponse Reponse cote ElasticSearch contenant la veritable taille du PDF du débat parlementaire.
   * @param esQep Question ecrite parlementaire cible.
   * @param updatedItems Liste d'elements mis a jour.
   * @return Une liste des questions ecrites parlementaires mise a jour.
   */
  public List<EsQuestionsEcritesParlementaires> updateListOfResults(SearchResponse<PdfMetadata> esResponse, EsQuestionsEcritesParlementaires esQep, List<EsQuestionsEcritesParlementaires> updatedItems) {
    if (esResponse.hits() != null && esResponse.hits().hits() != null) {
      for (Hit<PdfMetadata> sh : esResponse.hits().hits()) {
        PdfMetadata pdfMetadata = sh.source();
        if(pdfMetadata != null) {
          String displaySize = pdfMetadata.getDisplaySize();
          esQep.setDisplaySize(StringUtils.isNotEmpty(displaySize) ? displaySize : null);
          String pathToFile = pdfMetadata.getPathToFile();
          esQep.setPathToFile(StringUtils.isNotEmpty(pathToFile) ? pathToFile : null);
          updatedItems.add(esQep);
        }
      }
    }
    return updatedItems;
  }

  /**
   * Methode permettant de generer une facette a partir du contenu d'une aggregation.
   *
   * @param aggregation Aggregation cible.
   * @param esResponse Reponse elasticSearch mappee avec l'objet {@link QuestionsEcritesParlementairesListResponse}.
   */
  private void computeFacet(String aggegationName, Aggregate aggregation, QuestionsEcritesParlementairesListResponse esResponse) {
    if(aggegationName.equals(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName())) {
      Facet parlementTypesFacet = AbstractSearchFactory.createFacet(aggregation,
        ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getField(), null);
      esResponse.setTypesParlement(parlementTypesFacet);
    }
  }

  /**
   * Methode permettant d'ajouter des criteres a la requete de listing des questions ecrites parlementaires
   * si l'utilisateur en saisit.
   *
   * @param query Requete a alimenter.
   * @param request Requete effectuee par l'utilisateur et contenant les parametres de recherche.
   */
  private void addCriterias(BoolQuery.Builder query, QuestionsEcritesParlementairesListRequest request, boolean facetteSearch) {
    String timeInterval = request.getPeriodePublication();
    if (StringUtils.isNotBlank(timeInterval)) {
      String[] arrayPeriodePublication = timeInterval.split(">");
      int arrayPeriodePublicationSize = arrayPeriodePublication.length;
      if (arrayPeriodePublicationSize == 1) {
        // Saisie d'une date.
        query.must(q -> q.bool(bq -> bq
            .should(sq -> sq
              .term(tq -> tq.field(ES_FIELD_DATE_JO).value(timeInterval).boost(1.0f))
            ).minimumShouldMatch("1")
          )
        );
      } else if (arrayPeriodePublicationSize > 1) {
        // Saisie d'une periode.
        String inferiorDate = convertDate(arrayPeriodePublication[0], DATE_ORIGIN_PATTERN, DATE_TARGET_PATTERN);
        String superiorDate = convertDate(arrayPeriodePublication[1], DATE_ORIGIN_PATTERN, DATE_TARGET_PATTERN);
        query.must(q -> q
          .bool(bq -> bq
            .should(sq -> sq
              .range(rq -> rq
                .date(drq -> drq
                  .field(ES_FIELD_DATE_JO)
                  .gte(inferiorDate)
                  .lte(superiorDate)
                  .boost(1.0f)
                )
              )
            ).minimumShouldMatch("1")
          )
        );
      }
    }

    // Si un ou N types de parlements sont cochés par l'utilisateur.
    if(facetteSearch) {
      List<String> parlementTypes = request.getParlementTypes();
      if (!parlementTypes.isEmpty()) {
        query.must(QueryUtil.getInstance()
          .buildShouldTermsQuery(parlementTypes.toArray(new String[parlementTypes.size()]), ES_FIELD_SOURCE).build()._toQuery());
      }
    }
  }

  /**
   * Methode permettant de convertir les dates afin de faire correspondre les formats du formulaire et cote ElasticSearch.
   *
   * @param inputDateStr Date saisie dans le formulaire.
   * @param originalFormat Format initial de la date saisie.
   * @param esFormat Format cible de la date saisie.
   * @return Date convertie au format cible.
   */
  private String convertDate(String inputDateStr, String originalFormat, String esFormat) {
    String computedDate = StringUtils.EMPTY;
    if (StringUtils.isNotEmpty(inputDateStr)) {
      String chosenDate = inputDateStr.replaceAll("\\s+", "");
      DateFormat sdf = new SimpleDateFormat(originalFormat);
      Date date;
      try {
        date = sdf.parse(chosenDate);
        computedDate = new SimpleDateFormat(esFormat).format(date).replaceAll("([+]{1})([0])([0-9]{3})", "+0000");
      } catch (ParseException e) {
        LOGGER.error("Une erreur est survenue lors de la conversion de la date {} : ", inputDateStr, e);
      }
    }
    return computedDate;
  }

}
