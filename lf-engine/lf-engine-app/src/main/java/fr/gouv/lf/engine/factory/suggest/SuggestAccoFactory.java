package fr.gouv.lf.engine.factory.suggest;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation.Builder.ContainerBuilder;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoValue;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.search.enums.EsField;

public class SuggestAccoFactory implements ISuggestFactory<SuggestRequest> {

  private static final String SIRET_AGGREGATION_NAME = "siretAgg";

  private static final String RAISON_SOCIALE_AGGREGATION_NAME = "raisonSocialeAgg";

  /**
   * Nombre de résultats remontés par la suggestion
   */
  private static final int SUGGEST_SIZE = 10;

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
        EsIndexEnum.DATA_NEXT_ACCORD };

  private static final String SIRET_RS_SUGGEST_KEY = "siret_raison_sociale";

  private SuggestAccoFactory() {
  }

  private static class SuggestAccoFactoryHolder {
      private static final SuggestAccoFactory INSTANCE = new SuggestAccoFactory();

      private SuggestAccoFactoryHolder() {
      }
  }

  public static SuggestAccoFactory getInstance() {
      return SuggestAccoFactoryHolder.INSTANCE;
  }

  @Override
  public SearchRequest.Builder build(SuggestRequest request) {
      EsIndexEnum[] indexTypes = getIndex();

      SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);

      buildFields(searchRequest);

      buildQuery(searchRequest, request);

      buildAggregation(searchRequest);

      QueryUtil.getInstance().buildSize(searchRequest, 0);

      return searchRequest;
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
      BoolQuery.Builder query = buildSuggestAccoQuery(request.getSearchText());

      if (query.hasClauses()) {
        sourceBuilder.query(query.build()._toQuery());
      }
  }

  @Override
  public void buildAggregation(SearchRequest.Builder sourceBuilder) {
      ContainerBuilder aggregation = new Aggregation.Builder().terms(t -> t.field(EsField.SIRET.getEsFieldName()).size(SUGGEST_SIZE));
      ContainerBuilder aggregationRaisonSociale = new Aggregation.Builder().terms(t -> t.field(EsField.RAISON_SOCIALE.getEsFieldName()).size(SUGGEST_SIZE));
      aggregation.aggregations(RAISON_SOCIALE_AGGREGATION_NAME, aggregationRaisonSociale.build());
      sourceBuilder.aggregations(SIRET_AGGREGATION_NAME, aggregation.build());
  }

  @Override
  public EsIndexEnum[] getIndex() {
      return INDEXES;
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

  private BoolQuery.Builder buildSuggestAccoQuery(String searchValue) {
      BoolQuery.Builder query = new BoolQuery.Builder();

      // query for field
      MatchQuery siretMatchQuery = MatchQuery.of(mq -> mq.field(EsField.SIRET_AUTOCOMPLETION.getEsFieldName()).query(searchValue).operator(Operator.And));
      MatchQuery raisonSocialeMatchQuery = MatchQuery.of(mq -> mq.field(EsField.RAISON_SOCIALE_AUTOCOMPLETION.getEsFieldName()).query(searchValue).operator(Operator.And));

      // must match the searchvalue on filed
      query.should(siretMatchQuery._toQuery());
      query.should(raisonSocialeMatchQuery._toQuery());
      query.minimumShouldMatch("1");

      return query;
  }

  public SuggestAccoResponse transform(SearchResponse<?> response) {
      SuggestAccoResponse suggestResponse = new SuggestAccoResponse();

      long executionTime = response.took();

      List<SuggestAccoValue> values = getValues(response);

      suggestResponse.getResults().addAll(values);

      suggestResponse.setExecutionTime(executionTime);

      return suggestResponse;
  }

  private List<SuggestAccoValue> getValues(SearchResponse<?> response) {
      List<SuggestAccoValue> values = new ArrayList<>();

      StringTermsAggregate siretAgg = response.aggregations().get(SIRET_AGGREGATION_NAME).sterms();

      for (StringTermsBucket siretBucket : siretAgg.buckets().array()) {
        String siret = siretBucket.key().stringValue();
        StringTermsAggregate raisonSocialeAgg = siretBucket.aggregations().get(RAISON_SOCIALE_AGGREGATION_NAME).sterms();
        for (StringTermsBucket raisonSocialeBucket : raisonSocialeAgg.buckets().array()) {
            String raisonSociale = raisonSocialeBucket.key().stringValue();

            SuggestAccoValue suggestValue = new SuggestAccoValue();
            suggestValue.setSiret(siret);
            suggestValue.setRaisonSociale(raisonSociale);
            values.add(suggestValue);

            if (values.size() >= SUGGEST_SIZE) {
              break;
            }
        }

        if (values.size() >= SUGGEST_SIZE) {
            break;
        }
      }

      return values;
  }

}
