package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.PrefixQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.response.consult.GetListSectionResponse;
import org.springframework.stereotype.Component;

@Component
public class GetListSectionFactory extends AbstractGetFactory<Section> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_SECTION };

  /**
   * Constructeur privé
   */
  public GetListSectionFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String sectionCid = (String) args[0];

    EngineValidate.notBlank(sectionCid);

    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    boolQueryBuilder.should(TermQuery.of(tq -> tq.field("cid").value(sectionCid))._toQuery());
    boolQueryBuilder.should(PrefixQuery.of(pq -> pq.field("id").value(sectionCid))._toQuery());
    boolQueryBuilder.minimumShouldMatch("1");

    searchBuilder.query(boolQueryBuilder.build()._toQuery());
    searchBuilder.sort(so -> so.field(fs -> fs.field("dateDebut").order(SortOrder.Desc)));
    return searchBuilder;
  }

  @Override
  public GetListSectionResponse transform(SearchResponse<Section> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    GetListSectionResponse response = new GetListSectionResponse();
    if (esResponse.hits().total().value() > 0) {
      for (Hit<Section> hit : esResponse.hits().hits()) {

        Section section;
        try {
          section = hit.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        response.getListSection().add(section);
      }

    }
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
