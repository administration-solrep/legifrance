package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class GetListArticleByListCidFactory extends AbstractGetFactory<Article> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_ARTICLE };
  public static final String DATE_DEBUT = "dateDebut";

  /**
   * Constructeur privé
   */
  public GetListArticleByListCidFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length != 0);

    searchBuilder.query(TermsQuery.of(tq -> tq.field("cid")
        .terms(tqf -> tqf.value(Arrays.stream(args).map(FieldValue::of).toList()
          )
        )
      )._toQuery()
    );
    searchBuilder.sort(so -> so.field(FieldSort.of(fs -> fs.field(DATE_DEBUT).order(SortOrder.Desc))));
    searchBuilder.source(sc -> sc.fetch(true));

    return searchBuilder;
  }

  public SearchRequest.Builder buildQueryLite(Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length != 0);

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndex());

    List<String> fields = List.of("id", "cid", "etat", "versionArticle", DATE_DEBUT, "dateFin", "articleVersions");

    searchRequest.query(TermsQuery.of(tq -> tq.field("cid")
        .terms(tqf -> tqf.value(Arrays.stream(args).map(FieldValue::of).toList()
          )
        )
      )._toQuery()
    );
    searchRequest.sort(so -> so.field(FieldSort.of(fs -> fs.field(DATE_DEBUT).order(SortOrder.Desc))));
    searchRequest.source(sc -> sc.filter(sf -> sf.includes(fields)));
    searchRequest.size(50);

    return searchRequest;

  }

  @Override
  public GetListArticleResponse transform(SearchResponse<Article> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    GetListArticleResponse response = new GetListArticleResponse();
    List<String> idList = new ArrayList<>();

    if (esResponse.hits().total().value() > 0) {
      for (Hit<Article> hit : esResponse.hits().hits()) {

        Article article;
        try {
          article = hit.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        if(!idList.contains(article.getCid())) {
          response.getListArticle().add(article);
          idList.add(article.getCid());
        }
      }

    }
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
