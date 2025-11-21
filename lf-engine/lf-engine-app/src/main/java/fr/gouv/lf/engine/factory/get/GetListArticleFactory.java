package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;
import org.springframework.stereotype.Component;

@Component
public class GetListArticleFactory extends AbstractGetFactory<Article> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_ARTICLE };

  /**
   * Constructeur privé
   */
  public GetListArticleFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String articleCid = (String) args[0];

    EngineValidate.notBlank(articleCid);

    searchBuilder.query(TermQuery.of(tq -> tq.field("cid").value(articleCid))._toQuery());
    searchBuilder.sort(so -> so.field(sf -> sf.field("dateDebut").order(SortOrder.Desc)));

    return searchBuilder;
  }

  @Override
  public GetListArticleResponse transform(SearchResponse<Article> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    GetListArticleResponse response = new GetListArticleResponse();
    if (esResponse.hits().total().value() > 0) {
      for (Hit<Article> hit : esResponse.hits().hits()) {
        Article article;
        try {
          article = hit.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        response.getListArticle().add(article);
      }
    }
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
