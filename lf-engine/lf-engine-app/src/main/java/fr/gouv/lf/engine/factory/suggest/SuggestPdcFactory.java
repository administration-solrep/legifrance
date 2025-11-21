package fr.gouv.lf.engine.factory.suggest;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.AggregationBuilders;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.util.NamedValue;
import fr.gouv.lf.commons.core.enums.SuggestCategory;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestPdcRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestValue;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.List;

public class SuggestPdcFactory implements ISuggestFactory<SuggestRequest> {

  private static final String TITLE_SUGGEST_KEY = "title";
  private static final String LIBELLE_AGGREGATION_NAME = "libelleAgg";

  /**
   * Nombre de résultats remontés par la suggestion
   */
  private static final int SUGGEST_SIZE = 6;

  private static final EsIndexEnum[] INDEX_TYPES_JURI = new EsIndexEnum[] {
    EsIndexEnum.DATA_NOMENCLATURE_JURI };
  private static final EsIndexEnum[] INDEX_TYPES_CETA = new EsIndexEnum[] {
    EsIndexEnum.DATA_NOMENCLATURE_CETA };

  private SuggestPdcFactory() {
  }

  private static class SuggestPdcFactoryHolder {
    private static final SuggestPdcFactory INSTANCE = new SuggestPdcFactory();

    private SuggestPdcFactoryHolder() {
    }
  }

  public static SuggestPdcFactory getInstance() {
    return SuggestPdcFactoryHolder.INSTANCE;
  }

  public SearchRequest.Builder buildRequest(SuggestPdcRequest request) {
    EsIndexEnum[] indexTypes = getIndexTypes(request.getFond());

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);

    buildFields(searchRequest);

    buildQuery(searchRequest, request);

    buildAggregation(searchRequest);

    searchRequest.source(sc -> sc.fetch(false));
    QueryUtil.getInstance().buildSize(searchRequest, SUGGEST_SIZE);
    searchRequest.sort(so -> so.field(fs -> fs.field(EsField.PDC_LIBELLE_NIVEAU_NORMALIZER.getEsFieldName()).order(SortOrder.Asc)));

    return searchRequest;
  }

  @Override
  public SearchRequest.Builder build(SuggestRequest request) {
    return null;
  }

  @Override
  public void buildFields(SearchRequest.Builder sourceBuilder) {
    for (String storedField : getStoredFields()) {
      sourceBuilder.storedFields(storedField);
    }

    for (String docValueField : getDocValueFields()) {
      sourceBuilder.docvalueFields(faf -> faf.field(docValueField));
    }
  }

  @Override
  public void buildQuery(SearchRequest.Builder sourceBuilder, SuggestRequest request) {
    BoolQuery.Builder query = buildSuggestPdcQuery(request.getSearchText());

    if (query.hasClauses()) {
      sourceBuilder.query(query.build()._toQuery());
    }
  }

  @Override
  public void buildAggregation(SearchRequest.Builder sourceBuilder) {
    Aggregation aggregation = AggregationBuilders.terms(ta -> ta
      .field(EsField.PDC_LIBELLE_NIVEAU.getEsFieldName())
      .size(SUGGEST_SIZE)
      .order(List.of(NamedValue.of("_key", SortOrder.Asc)))
    );

    sourceBuilder.aggregations(LIBELLE_AGGREGATION_NAME, aggregation);
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return new EsIndexEnum[] {};
  }
  public EsIndexEnum[] getIndexTypes(String fond) {
    if(fond.equals("cetat") || fond.equals("ceta"))
      return INDEX_TYPES_CETA;
    else
      return INDEX_TYPES_JURI;
  }

  @Override
  public String[] getStoredFields() {
    return new String[] {};
  }

  @Override
  public String[] getDocValueFields() {
    return new String[] {};
  }

  @Override
  public String[] getDocSourceFields() {
    return ArrayUtils.EMPTY_STRING_ARRAY;
  }

  @Override
  public String[] getOrigins() {
    return new String[] {};
  }

  @Override
  public String[] getNatures() {
    return new String[] {};
  }

  @Override
  public String[] getHighlightFields() {
    return new String[] {};
  }

  private BoolQuery.Builder buildSuggestPdcQuery(String searchValue) {
    BoolQuery.Builder query = new BoolQuery.Builder();

    // query for field
    MultiMatchQuery matchQuery = MultiMatchQuery.of(mmq -> mmq
      .fields(List.of(EsField.PDC_LIBELLE_NIVEAU_AUTOCOMPLETION.getEsFieldName(), EsField.PDC_LIBELLE_NIVEAU_SEARCH.getEsFieldName()))
      .query(searchValue)
      .type(TextQueryType.CrossFields)
      .operator(Operator.And)
    );

    // On ne met pas les niveau 0 dans les suggestions
    RangeQuery range = RangeQuery.of(rq -> rq.number(nrq -> nrq.field(EsField.PDC_NIVEAU.getEsFieldName()).gte(1d)));

    // must match the searchvalue on filed
    query.must(matchQuery._toQuery());
    query.must(range._toQuery());

    return query;
  }

  public SuggestResponse transform(SearchResponse<?> response) {
    SuggestResponse suggestResponse = new SuggestResponse();

    HitsMetadata<?> hits = response.hits();

    long executionTime = response.took();
    long totalResultNumber = hits.total().value();

    List<SuggestValue> values = new ArrayList<>();
    StringTermsAggregate terms = response.aggregations().get(LIBELLE_AGGREGATION_NAME).sterms();
    if(!terms.buckets().array().isEmpty()){
      int i=1;
      String id;
      for (StringTermsBucket bucket : terms.buckets().array()) {
        String key = bucket.key().stringValue();
        id = ""+i;
        SuggestValue suggestValue = new SuggestValue();
        suggestValue.setId(id);
        suggestValue.setLabel(key);
        suggestValue.setOrigin("JURI");
        suggestValue.setCategorie(SuggestCategory.PDC);
        values.add(suggestValue);
        i=i+1;
      }
    }
    suggestResponse.getResults().addAll(values);

    suggestResponse.setExecutionTime(executionTime);
    suggestResponse.setTotalResultNumber(totalResultNumber);

    return suggestResponse;
  }

  public String getLabel(Hit<?> hit) {
    String label = hit.fields().get(EsField.PDC_LIBELLE_NIVEAU.getEsFieldName()).to(List.class).getFirst().toString();

    // Remplace le titre par le highlightTitre s'il existe
    if (hit.highlight() != null && hit.highlight().containsKey(EsField.PDC_LIBELLE_NIVEAU_SEARCH.getEsFieldName())) {
      List<String> highlightField = hit.highlight().get(EsField.PDC_LIBELLE_NIVEAU_SEARCH.getEsFieldName());
      if (!highlightField.isEmpty()) {
        label = ResponseTransformer.computeMarkHighlight(highlightField.getFirst());
      }
    }

    return label;
  }

}
