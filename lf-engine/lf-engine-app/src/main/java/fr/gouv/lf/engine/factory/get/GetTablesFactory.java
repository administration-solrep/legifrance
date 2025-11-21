package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.engine.api.model.response.consult.GetTableResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class GetTablesFactory extends AbstractGetFactory<FileMetadata> {

  private static final String TABLE_ORIGIN = "TB";
  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
        EsIndexEnum.DATA_NEXT_PDF_METADATA };

  /**
   * Constructeur privé
   */
  public GetTablesFactory() {
      // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
      EngineValidate.notNull(args);
      EngineValidate.notEmpty(args);
      EngineValidate.isTrue(args.length == 2);

      EngineValidate.isInstanceOf(Integer.class, args[0]);
      EngineValidate.isInstanceOf(Integer.class, args[1]);

      int startYear = (Integer) args[0];
      Integer endYear = (Integer) args[1];

      LocalDateTime computeStartYear = computeYear(startYear);
      LocalDateTime computeEndYear = computeYear(endYear);
      BoolQuery.Builder boolQuery = new BoolQuery.Builder();
      boolQuery.must(q -> q.range(rq -> rq.date(drq -> drq
    		  .field("datePubli")
    		  .gte(computeStartYear.toString())
    		  .lte(computeEndYear.toString())
    		  )));
      boolQuery.must(q -> q.term(tq -> tq.field("origine").value(TABLE_ORIGIN)));

      // Dans le pire des cas on retourne tout
      searchBuilder.from(0);
      searchBuilder.size(500);
      searchBuilder.query(boolQuery.build()._toQuery());
      searchBuilder.sort(so -> so.field(fs -> fs.field("type").order(SortOrder.Asc)));

      return searchBuilder;
  }

  private LocalDateTime computeYear(int year) {
      LocalDateTime start = LocalDateTime.now();
      start = start.withYear(year);
      start = start.withMonth(1);
      start = start.withDayOfMonth(1);
      start = start.withHour(0);
      start = start.withMinute(0);
      start = start.withSecond(0);
      start = start.withNano(0);
      return start;
  }

  @Override
  public GetTableResponse transform(SearchResponse<FileMetadata> esResponse, Object... args) {
      EngineValidate.notNull(esResponse);
      GetTableResponse response = new GetTableResponse();
      for (Hit<FileMetadata> hit : esResponse.hits().hits()) {

        FileMetadata table;
        try {
          table = hit.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        response.getTables().add(table);
      }
      response.setExecutionTime(esResponse.took());
      response.setTotalNbResult(esResponse.hits().total().value());
      return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
      return INDEXES;
  }

}
