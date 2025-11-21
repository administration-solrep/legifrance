package fr.gouv.lf.engine.factory.search.legi;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;

import static fr.gouv.lf.search.util.QueryBuilderUtils.createExponentialDecayFunction;

public class NearestVersionFactory {

  private static final SupplyFilter SUPPLY = SupplyFilter.CODE_RELEASE_DATE;

  private static final String[] STORED_FIELDS = new String[] { EsField.TITRE_SEARCH.getEsFieldName(),
    EsField.DATE_DEBUT_VERSION.getEsFieldName(), EsField.DATE_FIN_VERSION.getEsFieldName() };

  private static final String[] DOC_VALUE_FIELDS = new String[] { EsField.TITRE_SEARCH.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(), "cid", "nature", "etat", "id" };

  private NearestVersionFactory() {
    super();
  }

  private static class NearestVersionFactoryHolder {
    private NearestVersionFactoryHolder() {
      // NOP
    }

    private static final NearestVersionFactory instance = new NearestVersionFactory();
  }

  public static NearestVersionFactory getInstance() {
    return NearestVersionFactoryHolder.instance;
  }

  public SearchRequest build(Object... args) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndex());
    buildQuery(searchRequest, args);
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
    TermQuery termQuery = TermQuery.of(tq -> tq.field("cid").value(txtCid));
    boolQuery.must(termQuery._toQuery());
    if (StringUtils.isNotBlank(sectionCid)) {
      NestedQuery nestedQuery = NestedQuery.of(nq -> nq
        .path("articles")
        .query(q -> q.term(tq -> tq.field("articles.pathCid").value(sectionCid)))
        .scoreMode(ChildScoreMode.Max)
      );
      boolQuery.must(nestedQuery._toQuery());
    }

    searchBuilder.query(q -> q
      .functionScore(fsq -> fsq
        .query(boolQuery.build()._toQuery())
        .functions(fs -> fs.filter(fq -> fq.bool(bq -> bq
            .filter(termQuery._toQuery())
            .must(mq -> mq.range(rq -> rq.date(drq -> drq
              .field(EsField.DATE_DEBUT_VERSION.getEsFieldName()) .gt(""+date.getTime()))))))
          .exp(createExponentialDecayFunction(EsField.DATE_DEBUT_VERSION.getEsFieldName(),
            LocalDateTime.ofInstant(date.toInstant(), ZoneId.of(LegifranceDateUtils.DATES_TIMEZONE))).exp())
          .weight(100d))
        .functions(fs -> fs.filter(fq -> fq.bool(bq -> bq
            .filter(termQuery._toQuery())
            .must(mq -> mq.range(rq -> rq.date(drq -> drq
              .field(EsField.DATE_FIN_VERSION.getEsFieldName()) .lte(""+date.getTime()))))))
          .exp(createExponentialDecayFunction(EsField.DATE_FIN_VERSION.getEsFieldName(),
            LocalDateTime.ofInstant(date.toInstant(), ZoneId.of(LegifranceDateUtils.DATES_TIMEZONE))).exp())
          .weight(100d))
      ));

    searchBuilder.size(1);
    searchBuilder.source(sc -> sc.fetch(false));
    searchBuilder.storedFields(Arrays.asList(STORED_FIELDS));
    searchBuilder.docvalueFields(Arrays.stream(DOC_VALUE_FIELDS)
      .map(str -> FieldAndFormat.of(faf -> faf.field(str)))
      .toList());

    return searchBuilder;
  }

  public SearchTitle transform(SearchResponse<?> esResponse) {
    if (esResponse.hits().hits().size() == 1) {
      Hit<?> searchHit = esResponse.hits().hits().getFirst();
      SearchTitle title = new SearchTitle();
      title.setTitle(ResponseTransformer.getStringIfPresent(searchHit, EsField.TITRE_LONG.getEsFieldName()));
      title.setCid(ResponseTransformer.getStringIfPresent(searchHit, "cid"));
      title.setStartDate(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
        searchHit.fields().get(EsField.DATE_DEBUT_VERSION.getEsFieldName())).orElse(null));
      title.setEndDate(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
        searchHit.fields().get(EsField.DATE_FIN_VERSION.getEsFieldName())).orElse(null));
      title.setNature(ResponseTransformer.getStringIfPresent(searchHit, "nature"));
      return title;
    }
    return null;
  }

  public EsIndexEnum[] getIndex() {
    return SUPPLY.getIndexes();
  }

}
