package fr.gouv.lf.engine.factory.list;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.CalendarInterval;
import co.elastic.clients.elasticsearch._types.aggregations.DateHistogramBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.util.NamedValue;
import fr.gouv.lf.commons.core.enums.facet.ListBodmrFacet;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.BodmrSort;
import fr.gouv.lf.commons.impl.model.bodmr.Bodmr;
import fr.gouv.lf.engine.api.model.request.list.BodmrListRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.BodmrListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.service.SortUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ListBodmrFactory {

  private static final Logger logger = LoggerFactory.getLogger(ListBodmrFactory.class);

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_BODMR };

  public ListBodmrFactory() {
    // NOP
  }

  /**
   * Methode permettant de construire la requete ES afin de rechercher les BODMR.
   *
   * @param request Requete contenant les parametres de recherche des BODMR.
   * @return Requete ES afin de rechercher les BODMR.
   */
  public SearchRequest.Builder build(BodmrListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEXES);

    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    addYearCriteria(boolQuery, request.getYears());
    searchRequest.aggregations(
      ListBodmrFacet.YEARS.getName(),
      agg -> agg.dateHistogram(da -> da
        .field(ListBodmrFacet.YEARS.getField())
        .calendarInterval(CalendarInterval.Year)
        .format("yyyy")
        .order(List.of(NamedValue.of("_key", SortOrder.Desc)))
      )
    );

    // Ajout des parametres de pagination saisis dans le formulaire.
    int pageNumber = request.getPageNumber();
    int pageSize = request.getPageSize();
    QueryUtil.getInstance().buildPagination(searchRequest, pageNumber, pageSize);

    // Ajout des parametres de tri saisis dans le formulaire.
    String sortValue = request.getSort();
    if (StringUtils.isNotEmpty(sortValue)) {
      BodmrSort sort = BodmrSort.valueOf(sortValue);
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(sort));
    } else {
      // Affichage des resultats par ordre antechronologique (i.e du plus recent au plus ancien).
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(BodmrSort.PUBLICATION_DATE_DESC));
    }

    searchRequest.query(boolQuery.build()._toQuery());

    // Ajout du nombre de resultats par page (10 par defaut).
    searchRequest.size(pageSize != 0 ? pageSize : 10);

    return searchRequest;
  }

  /**
   * Methode permettant de transformer la reponse ES (requete principale).
   *
   * @param esResponse Reponse ES contenant les BODMR.
   * @param pdfFileNames Liste des noms des pdf associés
   * @return Reponse ES transformee, contenant les BODMR.
   */
  public BodmrListResponse transform(SearchResponse<Bodmr> esResponse, List<String> pdfFileNames) {
    BodmrListResponse response = new BodmrListResponse();

    List<Bodmr> results = new ArrayList<>();

    if(esResponse != null) {
      if (esResponse.hits() != null && esResponse.hits().hits() != null) {
        for (Hit<Bodmr> sh : esResponse.hits().hits()) {
          Bodmr bodmr = sh.source();
          if(bodmr != null) {
            pdfFileNames.add(bodmr.getTexts().getPdfName());
            results.add(bodmr);
          }
        }
      }

      Map<String, Aggregate> aggregations = esResponse.aggregations();
      if (aggregations != null) {
        Aggregate agg = aggregations.get(ListBodmrFacet.YEARS.getName());

        Map<String, Integer> map = new TreeMap<>(Collections.reverseOrder());
        for (DateHistogramBucket bucket : agg.dateHistogram().buckets().array()) {
          map.put(bucket.keyAsString(), (int) bucket.docCount());
        }

        Facet years = new Facet();
        years.setField(ListBodmrFacet.YEARS.getField());
        years.setValues(map);
        response.setYears(years);

      }

      response.setResults(results);
      response.setExecutionTime(esResponse.took());
      response.setTotalResultNumber(esResponse.hits().total().value());

    }

    return response;
  }

  /**
   * Methode permettant de transformer la reponse ES (requete secondaire permetant de récupérer l'ensemble des années pour la facette).
   *
   * @param esResponse Reponse ES contenant les BODMR.
   * @return Reponse ES transformee, contenant l'ensemble des années disponibles.
   */
  public BodmrListResponse transform(SearchResponse<Bodmr> esResponse) {
    BodmrListResponse response = new BodmrListResponse();

    if(esResponse != null) {
      Map<String, Aggregate> aggregations = esResponse.aggregations();
      if (aggregations != null) {
        Aggregate agg = aggregations.get(ListBodmrFacet.YEARS.getName());

        Map<String, Integer> map = new TreeMap<>(Collections.reverseOrder());
        if (agg.dateHistogram().buckets().isArray()) {
          for (DateHistogramBucket bucket : agg.dateHistogram().buckets().array()) {
            map.put(bucket.keyAsString(), (int) bucket.docCount());
          }
        } else if (agg.dateHistogram().buckets().isKeyed()) {
          for (Map.Entry<String, DateHistogramBucket> bucket : agg.dateHistogram().buckets().keyed().entrySet()) {
            map.put(bucket.getKey(), (int) bucket.getValue().docCount());
          }
        }

        Facet years = new Facet();
        years.setField(ListBodmrFacet.YEARS.getField());
        years.setValues(map);
        response.setYears(years);

      }

      response.setExecutionTime(esResponse.took());

    }

    return response;
  }

  private void addYearCriteria(BoolQuery.Builder boolQuery, List<String> years) {
    BoolQuery.Builder yearQuery = new BoolQuery.Builder();

    Calendar cal = Calendar.getInstance();

    for (String year : years) {
      cal.set(Integer.parseInt(year), 0, 1, 0, 0, 0);
      cal.set(Calendar.MILLISECOND, 0);
      Date start = cal.getTime();

      cal.set(Integer.parseInt(year), 11, 31, 0, 0, 0);
      cal.set(Calendar.MILLISECOND, 0);
      Date end = cal.getTime();

      yearQuery.should(RangeQuery.of(rq -> rq.date(drq -> drq
        .field(ListBodmrFacet.YEARS.getField())
        .gte(""+start.getTime())
        .lte(""+end.getTime())))._toQuery());
    }
    yearQuery.minimumShouldMatch("1");
    boolQuery.must(yearQuery.build()._toQuery());
  }

}
