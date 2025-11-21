package fr.gouv.lf.engine.factory.list;


import java.util.List;
import java.util.Map.Entry;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.aggregations.TopHitsAggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.FieldAndFormat;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.dl.Legislature;
import fr.gouv.lf.engine.api.model.response.list.LegislaturesListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.transformer.ListTransformer;

public class ListLegislatureFactory {

  private static final String LEGISLATURE_SUB_AGGREGATION_NAME = "legislatures";
  private static final String LEGISLATURE_AGGREGATION_NAME = "ids";

  private ListLegislatureFactory() {
  }

  private static class ListLegislatureFactoryHolder {
      private static final ListLegislatureFactory INSTANCE = new ListLegislatureFactory();

      private ListLegislatureFactoryHolder() {
      }
  }

  public static ListLegislatureFactory getInstance() {
      return ListLegislatureFactoryHolder.INSTANCE;
  }

  public SearchRequest build() {
      SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF);

      searchRequest.query(q -> q.matchAll(ma -> ma));
      searchRequest.size(0);
      List<String> topHitsFields = List.of("legislature.id","legislature.libelle","legislature.dateDebut","legislature.dateFin");

      final Aggregation topHitsLegislatureAggregation = Aggregation.of(a -> a
    		  .topHits(th -> th
    				  .docvalueFields(topHitsFields.stream().map(str -> FieldAndFormat.of(faf -> faf.field(str))).toList())
    				  .size(1)
    				  .sort(so -> so.field(fs -> fs.field("legislature.dateDebut").order(SortOrder.Desc)))));

      final Aggregation legislatureAggregation = Aggregation.of(a -> a
    		  .terms(t -> t.field("legislature.id").size(100))
    		  .aggregations(LEGISLATURE_SUB_AGGREGATION_NAME, topHitsLegislatureAggregation)
    		  );

      searchRequest.aggregations(LEGISLATURE_AGGREGATION_NAME, legislatureAggregation);

      return searchRequest.build();
  }

  public LegislaturesListResponse transform(SearchResponse<Legislature> response) {
      LegislaturesListResponse result = new LegislaturesListResponse();

      result.setExecutionTime(response.took());

      for (Entry<String, Aggregate> agg : response.aggregations().entrySet()) {
        if (agg.getKey().equals(LEGISLATURE_AGGREGATION_NAME) && agg.getValue().isSterms()) {
            StringTermsAggregate stAgg = agg.getValue().sterms();
            for (StringTermsBucket bucket : stAgg.buckets().array()) {
              for (Entry<String, Aggregate> subAgg : bucket.aggregations().entrySet()) {
                  if (subAgg.getKey().equals(LEGISLATURE_SUB_AGGREGATION_NAME) && subAgg.getValue().isTopHits()) {
                    TopHitsAggregate ithSubAgg = subAgg.getValue().topHits();
                    if (ithSubAgg.hits().total().value() > 1) {
                        Legislature l = ListTransformer.transformLegislature(ithSubAgg.hits().hits().getFirst());
                        result.getLegislatures().add(l);
                    }
                  }
              }
            }
        }
      }

      return result;
  }

}
