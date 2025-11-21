package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import org.springframework.stereotype.Component;

@Component
public class GetArticleFactory extends AbstractGetFactory<Article> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_ARTICLE };

  /**
   * Constructeur privé
   */
  public GetArticleFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String articleId = (String) args[0];

    EngineValidate.notBlank(articleId);

    searchBuilder.query(TermQuery.of(tq -> tq.field("id").value(articleId))._toQuery());

    return searchBuilder;
  }

  @Override
  public GetArticleResponse transform(SearchResponse<Article> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    GetArticleResponse response = new GetArticleResponse();
    if (esResponse.hits().total().value() == 1) {
      Hit<Article> firstHit = esResponse.hits().hits().getFirst();
      try {
        response.setArticle(firstHit.source());
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    }
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
