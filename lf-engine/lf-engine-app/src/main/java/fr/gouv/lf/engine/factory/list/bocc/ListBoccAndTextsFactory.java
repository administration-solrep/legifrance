package fr.gouv.lf.engine.factory.list.bocc;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.FilterAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.NestedAggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHits;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccAndTextListRequest;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.service.SortUtil;
import fr.gouv.lf.engine.util.FundUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.Map.Entry;

@Component
public class ListBoccAndTextsFactory {

  private static final EsIndexEnum[] INDEX_BOCC = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_BOCC };
  private static final String ES_FIELD_GLOBAL_BOCC = "globalBocc";
  private static final String ES_FIELD_TEXTS_IDCCS = "texts.idccs";
  private static final String ES_FIELD_TEXTS_TITLE = "texts.title.search";
  private static final String ES_FIELD_TEXTS = "texts";
  private static final String ES_FIELD_ID_TECH_INJ = "idTechInjection";
  private static final String ES_LABEL_NESTED_DOC = "nested_doc";
  private static final String ES_LABEL_FILTRED_TEXTS = "filtred_texts";
  private static final int ES_INNER_HITS_SIZE = 100;
  private static final String[] GLOBAL_BOCC_FIELDS = new String[] {
    ES_FIELD_ID_TECH_INJ,
    ES_FIELD_GLOBAL_BOCC
  };
  private static final String[] BOCC_FIELDS_EXCLUDED = new String[] {
    ES_FIELD_TEXTS
  };

  // Constructeur prive.
  public ListBoccAndTextsFactory() {
  }

  /**
   * Methode permettant de construire la requete ES afin de rechercher les BOCC globaux.
   *
   * @param request Requete contenant les parametres de recherche des BOCC globaux.
   * @return Requete ES afin de rechercher les BOCC globaux.
   */
  public SearchRequest build(BoccAndTextListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_BOCC);
    String idcc = request.getIdcc();
    String titre = request.getTitre();

    // Ajout des champs a recuperer ou exclure de la recherche.
    String[] includeFields = GLOBAL_BOCC_FIELDS;
    String[] excludeFields = BOCC_FIELDS_EXCLUDED;
    searchRequest.source(sc -> sc.filter(sf -> sf.includes(Arrays.asList(includeFields)).excludes(Arrays.asList(excludeFields))));

    BoolQuery.Builder query = new BoolQuery.Builder();
    // Ajout de l'intervalle de publication des BOCCs globaux.
    FundUtils.addDateCriteriaToQuery(query, request.getIntervalPublication(), "globalBocc.dateParution");

    // création de la query qui sera mise dans la nested query, filtrage sur idcc ou
    // titre ou les deux
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    if (StringUtils.isNotBlank(idcc)) {
      MatchQuery.Builder matchQueryIdcc = new MatchQuery.Builder().field(ES_FIELD_TEXTS_IDCCS).query(idcc);
      boolQuery.must(matchQueryIdcc.build()._toQuery());
    }

    if (StringUtils.isNotBlank(titre)) {
      MatchQuery.Builder matchQueryTitre = new MatchQuery.Builder().field(ES_FIELD_TEXTS_TITLE).query(titre).operator(Operator.And);
      boolQuery.must(matchQueryTitre.build()._toQuery());
    }

    //add aggregations to get the number of texts that matched with the idcc searched

    Query aggQuery = boolQuery.build()._toQuery();
    Aggregation nestedAggregation = Aggregation.of(a -> a
      .nested(na -> na.path(ES_FIELD_TEXTS))
      .aggregations(ES_LABEL_FILTRED_TEXTS, sa -> sa.filter(aggQuery))
    );

    // Ajout de la nested query pour matcher avec les BOCC qui ont dans leurs textes
    // l'IDCC recherché
    NestedQuery.Builder nestedQuery = new NestedQuery.Builder().path(ES_FIELD_TEXTS)
      .query(aggQuery).scoreMode(ChildScoreMode.Avg);

    // Ajout des innerHits à la nested query qui nous permettra d'avoir les texts
    // (enfants) qui ont matché avec les critères de recherche idcc ou titre ou les
    // deux
    nestedQuery.innerHits(new InnerHits.Builder().size(ES_INNER_HITS_SIZE).build());
    //rajout de la nestedQuery au niveau des clauses Must de la boolquery
    query.must(nestedQuery.build()._toQuery());
    searchRequest.query(query.build()._toQuery());
    searchRequest.aggregations(ES_LABEL_NESTED_DOC, nestedAggregation);

    // Ajout des parametres de pagination saisis dans le formulaire.
    int pageNumber = request.getPageNumber();
    int pageSize = request.getPageSize();
    QueryUtil.getInstance().buildPagination(searchRequest, pageNumber, pageSize);

    // Ajout des parametres de tri saisis dans le formulaire.
    String sortValue = request.getSortValue();
    if (StringUtils.isNotEmpty(sortValue)) {
      BoccSort sort = BoccSort.valueOf(sortValue);
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(sort, Boolean.TRUE));
    } else {
      // Affichage des resultats par ordre antechronologique
      // (i.e du plus recent au plus ancien).
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(BoccSort.BOCC_SORT_DESC, Boolean.TRUE));
    }

    // Ajout du nombre de resultats par page.
    searchRequest.size(pageSize > 0 ? pageSize : 10);

    return searchRequest.build();
  }

  /**
   * Methode permettant de transformer la reponse ES.
   *
   * @param searchResponse Reponse ES contenant les BOCC globaux ainsi que leurs textes unitaires.
   * @param boccPdfFileNames pdf des bocc.
   * @param textsPdfFileNames pdf des textes unitaires.
   * @return Reponse ES transformee, contenant les BOCC globaux ainsi que leurs textes unitaires.
   */
  public BoccGlobalListResponse transform(SearchResponse<EsParutionBocc> searchResponse, List<String> boccPdfFileNames, List<String> textsPdfFileNames) {
    BoccGlobalListResponse response = new BoccGlobalListResponse();
    List<EsParutionBocc> boccs = new ArrayList<>();

    if(searchResponse.hits() != null && searchResponse.hits().hits() != null) {
      for (Hit<EsParutionBocc> sh : searchResponse.hits().hits()) {

        // Mapping du searchHit avec le modele "EsParutionBocc".
        EsParutionBocc esParutionBocc = sh.source();

        if(esParutionBocc != null) {
          // Transformations supplementaires fait sur l'objet mappe.
          completeTransform(esParutionBocc, boccPdfFileNames);

          //Récupération des texts pour un bocc depuis les innerHits
          List<EsTextBocc> texts = extractTextsFromInnerHits(textsPdfFileNames, sh);
          //on met les textes unitaires relatifs au BOCC dans l'object
          esParutionBocc.setTexts(texts);
          boccs.add(esParutionBocc);
        }
      }

      Map<String, Aggregate> aggregationsMap = searchResponse.aggregations();
      NestedAggregate nestedDoc = aggregationsMap.get(ES_LABEL_NESTED_DOC).nested();
      Map<String, Aggregate> nestedDocAggs = nestedDoc.aggregations();
      if(nestedDocAggs != null ) {
        FilterAggregate filtredTextsAggs = nestedDocAggs.get(ES_LABEL_FILTRED_TEXTS).filter();
        response.setTotalResultIdcc(filtredTextsAggs.docCount());
      }


      response.setResults(boccs);
      response.setExecutionTime(searchResponse.took());
      response.setTotalResultNumber(searchResponse.hits().total().value());
      response.setTotalResultBocc(searchResponse.hits().total().value());

    }
    return response;
  }

  /** méthode qui permet d'extraire les textes unitaires pour un bocc à partir des innerHits
   * @param textsPdfFileNames
   * @param sh searchHit
   * @return une liste des textes unitaires du BOCC
   */
  private List<EsTextBocc> extractTextsFromInnerHits(List<String> textsPdfFileNames, Hit<EsParutionBocc> sh) {

    //récupération des innerHits qui représentent les textes unitaires d'un BOCC
    Map<String, InnerHitsResult> innerHits = sh.innerHits();
    //list tests qui représente les textes unitaire d'un BOCC
    List<EsTextBocc> texts = new ArrayList<>();
    //parcours de la map pour récupérer les textes unitaires
    for (Entry<String, InnerHitsResult> innerTexts : innerHits.entrySet()) {
      if (ES_FIELD_TEXTS.equals(innerTexts.getKey())) {
        //récupération des searchHits et conversion en liste
        List<Hit<JsonData>> textsHits = innerTexts.getValue().hits().hits();
        if (!textsHits.isEmpty()) {
          //parcours de la liste des searchHits et récupération des textes unitaires et ajout dans la liste texts
          textsHits.stream().filter(Objects::nonNull).forEach(text -> {
            EsTextBocc data;
            try {
              data = text.source().to(EsTextBocc.class);
            } catch (Exception e) {
              throw new RuntimeException(e);
            }
            if (data != null) {
              textsPdfFileNames.add(data.getFileName());
              texts.add(data);
            }
          });
        }
      }
    }
    return texts;
  }

  /**
   * Methode permettant de transformer un searchHit en modele ES.
   *
   * @param searchHit Hit ES contenant un resultat de recherche.
   * @param clazz Modele ES cible.
   * @return Modele ES valorise a partir d'un searchHit.
   */
  public T convertToEsModel(Hit<Object> searchHit, Class<T> clazz) {
    try {
      return JsonData.of(searchHit.source(), new JacksonJsonpMapper()).to(clazz);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Methode permettant de completer la transformation d'un BOCC global.
   *
   * @param esParutionBocc BOCC global cible.
   */
  private void completeTransform(EsParutionBocc esParutionBocc, List<String> pdfFileNames) {
    if(esParutionBocc.getTexts() == null) {
      esParutionBocc.setTexts(new ArrayList<>());
    }
    // Ajout de la reference du PDF associe.
    if(esParutionBocc.getGlobalBocc() != null && StringUtils.isNotEmpty(esParutionBocc.getGlobalBocc().getFileName())) {
      pdfFileNames.add(esParutionBocc.getGlobalBocc().getFileName());
    }
  }



}
