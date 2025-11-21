package fr.gouv.lf.engine.factory.search.legi;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;

import static fr.gouv.lf.search.util.QueryBuilderUtils.createExponentialDecayFunction;

@Component
public class CanonicalVersionFactory {

  private static final SupplyFilter SUPPLY = SupplyFilter.CODE_RELEASE_DATE;

  private static final String[] STORED_FIELDS = new String[] { EsField.TITRE_SEARCH.getEsFieldName(),
    EsField.DATE_DEBUT_VERSION.getEsFieldName(), EsField.DATE_FIN_VERSION.getEsFieldName() };

  private static final String[] DOC_VALUE_FIELDS = new String[] { EsField.TITRE_SEARCH.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(), EsField.DATE_DEBUT_VERSION.getEsFieldName(), EsField.DATE_FIN_VERSION.getEsFieldName() ,"cid", "nature", "etat", "id" };


  public CanonicalVersionFactory() {
    super();
  }


  public SearchRequest.Builder build(Object... args) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndex());
    buildQuery(searchRequest, args);
    return searchRequest;
  }


  public SearchRequest buildArticle(Object... args) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(EsIndexEnum.DATA_NEXT_ARTICLE);
    buildArticleQuery(searchRequest, args);
    return searchRequest.build();
  }

  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 3);

    EngineValidate.isInstanceOf(String.class, args[0]);
    String txtCid = (String) args[0];
    EngineValidate.notBlank(txtCid);
    EngineValidate.isInstanceOf(Date.class, args[1]);
    Date date = (Date) args[1];
    final String sectionCid;
    if (args[2] != null) {
      EngineValidate.isInstanceOf(String.class, args[2]);
      sectionCid = (String) args[2];
      EngineValidate.notBlank(sectionCid);
    } else {
      sectionCid = null;
    }

    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    TermQuery cidQuery = new TermQuery.Builder().field("cid").value(txtCid).build();

    boolQuery
      .must(cidQuery._toQuery())
      .must(BoolQuery.of(bq -> bq
          .should(TermQuery.of(tq -> tq
            .field(EsField.ETAT.getEsFieldName()).value(EtatJuridique.ABROGE_DIFF.name()))._toQuery())
          .should(TermQuery.of(tq -> tq
            .field(EsField.ETAT.getEsFieldName()).value(EtatJuridique.VIGUEUR.name()))._toQuery())
          .minimumShouldMatch("1")
        )._toQuery()
      );

    if (StringUtils.isNotBlank(sectionCid)) {
      NestedQuery.Builder nestedQuery = new NestedQuery.Builder()
        .path("articles")
        .query(TermQuery.of(tq -> tq.field("articles.pathCid").value(sectionCid))._toQuery())
        .scoreMode(ChildScoreMode.Max);
      boolQuery.must(nestedQuery.build()._toQuery());
    }

    searchBuilder.query(FunctionScoreQuery.of(fsq -> fsq
        .query(boolQuery.build()._toQuery())
        .functions(fs -> fs
          .filter(q -> q
            .bool(bq -> bq
              .filter(cidQuery._toQuery())
              .must(mq -> mq.range(rq -> rq.date(drq -> drq
                .field(EsField.DATE_DEBUT_VERSION.getEsFieldName())
                .lte(""+date.getTime()))))))
          .weight(100d)
          .exp(createExponentialDecayFunction(EsField.DATE_DEBUT_VERSION.getEsFieldName(),
            LocalDateTime.ofInstant(date.toInstant(), ZoneId.of(LegifranceDateUtils.DATES_TIMEZONE))).exp())
        )
      )._toQuery()
    );

    searchBuilder.size(1);
    searchBuilder.source(sc -> sc.fetch(false));
    searchBuilder.storedFields(Arrays.asList(STORED_FIELDS));
    searchBuilder.docvalueFields(Arrays.stream(DOC_VALUE_FIELDS).map(str -> FieldAndFormat.of(faf -> faf.field(str))).toList());
    return searchBuilder;
  }

  public SearchRequest.Builder buildArticleQuery(SearchRequest.Builder sourceBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String articleId = (String) args[0];

    EngineValidate.notBlank(articleId);

    sourceBuilder.query(TermQuery.of(tq -> tq.field("id").value(articleId))._toQuery());
    sourceBuilder.source(sc -> sc.filter(sf -> sf.includes("articleVersions")));

    return sourceBuilder;
  }

  public SearchRequest.Builder buildTableOfContentsRequest(Object... args) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(EsIndexEnum.DATA_NEXT_SOMMAIRE);

    buildQuery(searchRequest, args);

    return searchRequest;
  }

  public SearchCanonicalVersionResponse transform(SearchResponse<Object> esResponse) {
    if (esResponse.hits().hits().size() == 1) {
      Hit<Object> searchHit = esResponse.hits().hits().getFirst();
      SearchCanonicalVersionResponse canonical = new SearchCanonicalVersionResponse();
      canonical.setCid(ResponseTransformer.getStringIfPresent(searchHit, "cid"));
      canonical.setDateDebut(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
        searchHit.fields().get(EsField.DATE_DEBUT_VERSION.getEsFieldName())).orElse(null));
      canonical.setDateFin(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
        searchHit.fields().get(EsField.DATE_FIN_VERSION.getEsFieldName())).orElse(null));
      return canonical;
    }
    return null;
  }

  public SearchCanonicalArticleVersionResponse transformArticle(SearchResponse<Article> esResponse) {
    if (esResponse.hits().hits().size() == 1) {
      Hit<Article> searchHit = esResponse.hits().hits().getFirst();

      SearchCanonicalArticleVersionResponse canonical = new SearchCanonicalArticleVersionResponse();
      canonical.setArticleVersions(searchHit.source().getArticleVersions());
      return canonical;
    }
    return null;
  }

  public EsIndexEnum[] getIndex() {
    return SUPPLY.getIndexes();
  }

}
