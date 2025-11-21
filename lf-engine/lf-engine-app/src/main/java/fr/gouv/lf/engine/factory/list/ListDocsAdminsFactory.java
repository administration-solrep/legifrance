package fr.gouv.lf.engine.factory.list;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.*;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.util.NamedValue;
import fr.gouv.lf.commons.core.enums.facet.ListDocsAdminsFacet;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.da.DocumentAdministratif;
import fr.gouv.lf.engine.api.model.request.list.DocsAdminsListRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.DocsAdminsListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ListDocsAdminsFactory {

  private static final String TOP_HITS_AGG_NAME = "subHits";
  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_DOCUMENT_ADMINISTRATIF };

  public ListDocsAdminsFactory() {}

  public SearchRequest.Builder build(DocsAdminsListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEXES);
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    addYearCriteria(boolQuery, request.getYears());

    searchRequest.aggregations(ListDocsAdminsFacet.YEARS.getName(), a -> a
      .dateHistogram(dha -> dha
        .field(ListDocsAdminsFacet.YEARS.getField())
        .calendarInterval(CalendarInterval.Year)
        .format("yyyy")
        .order(List.of(NamedValue.of("_key", SortOrder.Desc)))
      )
      .aggregations(TOP_HITS_AGG_NAME, sa -> sa
        .topHits(th -> th
          .size(100)
          .sort(so -> so.field(fs -> fs.field(ListDocsAdminsFacet.YEARS.getField()).order(SortOrder.Asc))))
      )
    );

    searchRequest.query(boolQuery.build()._toQuery());
    searchRequest.size(0);

    return searchRequest;
  }

  private void addYearCriteria(BoolQuery.Builder boolQuery, List<String> years) {
    BoolQuery.Builder yearQuery = new BoolQuery.Builder();

    Calendar cal = Calendar.getInstance();

    for (String year : years) {
      cal.set(Integer.parseInt(year), Calendar.JANUARY, 1, 0, 0, 0);
      cal.set(Calendar.MILLISECOND, 0);
      Date start = cal.getTime();

      cal.set(Integer.parseInt(year), Calendar.DECEMBER, 31, 0, 0, 0);
      cal.set(Calendar.MILLISECOND, 0);
      Date end = cal.getTime();

      yearQuery.should(sq -> sq.range(rq -> rq.date(drq -> drq
        .field(ListDocsAdminsFacet.YEARS.getField()).gte(""+start.getTime()).lte(""+end.getTime()))));
    }
    yearQuery.minimumShouldMatch("1");
    boolQuery.must(yearQuery.build()._toQuery());
  }

  public DocsAdminsListResponse transform(SearchResponse<DocumentAdministratif> esResponse) {
    DocsAdminsListResponse response = new DocsAdminsListResponse();

    Map<String, Aggregate> aggregations = esResponse.aggregations();
    if (aggregations != null) {
      DateHistogramAggregate agg = aggregations.get(ListDocsAdminsFacet.YEARS.getName()).dateHistogram();

      Map<String, Integer> map = new TreeMap<>(Collections.reverseOrder());
      long totalResult = 0;
      for (DateHistogramBucket bucket : agg.buckets().array()) {
        totalResult += bucket.docCount();
        map.put(bucket.keyAsString(), (int) bucket.docCount());
        transformSubAgg(response, bucket);
      }
      Facet years = new Facet();
      years.setField(ListDocsAdminsFacet.YEARS.getField());
      years.setValues(map);
      response.setYears(years);

      response.setTotalResultNumber(totalResult);
    }

    return response;
  }

  private void transformSubAgg(DocsAdminsListResponse response, DateHistogramBucket bucket) {
    TopHitsAggregate topHits = bucket.aggregations().get(TOP_HITS_AGG_NAME).topHits();
    for (Hit<JsonData> hit : topHits.hits().hits()) {
      DocumentAdministratif fromJson;
      try {
        fromJson = hit.source().to(DocumentAdministratif.class);
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
      response.getResults().add(fromJson);
    }
  }

}
