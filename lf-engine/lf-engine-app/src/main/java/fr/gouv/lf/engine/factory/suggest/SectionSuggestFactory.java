package fr.gouv.lf.engine.factory.suggest;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHits;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.core.enums.SuggestCategory;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestValue;
import fr.gouv.lf.search.enums.Boost;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.ArrayUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SectionSuggestFactory extends AbstractSuggestFactory {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_JORF_COMPUTED, EsIndexEnum.DATA_NEXT_KALI_TEXT,
    EsIndexEnum.DATA_NEXT_LEGI_COMPUTED };
  private static final String[] STORED_FIELDS = new String[] {
    EsField.TITRE_SEARCH.getEsFieldName() };
  private static final String[] DOC_VALUE_FIELDS = new String[] { EsField.CID.getEsFieldName(),
    EsField.ORIGINE.getEsFieldName(), EsField.NATURE.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(), EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName() };
  private static final String[] HIGHLIGHT_FIELDS = new String[] {};
  public static final String ARTICLES = "articles";

  private SectionSuggestFactory() {
  }

  private static class SectionSuggestFactoryHolder {
    private static final SectionSuggestFactory INSTANCE = new SectionSuggestFactory();

    private SectionSuggestFactoryHolder() {
    }
  }

  public static SectionSuggestFactory getInstance() {
    return SectionSuggestFactoryHolder.INSTANCE;
  }

  @Override
  public SearchRequest.Builder build(SuggestSupplyRequest request) {

    SearchRequest.Builder searchRequest = super.build(request);

    searchRequest.source(sc -> sc.fetch(false));

    return searchRequest;
  }

  @Override
  public void buildQuery(SearchRequest.Builder searchSource, SuggestSupplyRequest request) {
    BoolQuery.Builder query = buildSuggestSectionQuery(request.getSearchText());

    query = buildSupplyQuery(request.getSupplies(), query);

    if (query.hasClauses()) {
      searchSource.query(query.build()._toQuery());
    }
  }

  private BoolQuery.Builder buildSuggestSectionQuery(String searchText) {
    BoolQuery.Builder query = new BoolQuery.Builder();

    InnerHits.Builder articlesInnerHits = new InnerHits.Builder()
      .docvalueFields(faf -> faf.field(EsField.ARTICLE_PATH_CID.getEsFieldName()))
      .storedFields(Arrays.asList(EsField.ARTICLE_PATH_TITLE.getEsFieldName()))
      .ignoreUnmapped(true);

    query.must(q -> q.nested(nq -> nq
        .path(ARTICLES)
        .query(nqq -> nqq.multiMatch(mm -> mm
            .fields(List.of(EsField.ARTICLE_PATH_TITLE_AUTOCOMPLETION.getEsFieldName(),EsField.ARTICLE_PATH_TITLE.getEsFieldName()))
            .boost(Boost.SUGGEST_PATH_TITLE_AUTO_COMPIITION_SEC.getWeight())
            .query(searchText)
            .type(TextQueryType.CrossFields)
            .operator(Operator.And)
          )
        )
        .ignoreUnmapped(true)
        .innerHits(articlesInnerHits.build())
      )
    );

    return query;
  }

  public void buildAggregation(SearchRequest.Builder sourceBuilder) {
    // NOP
  }

  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

  public String[] getStoredFields() {
    return STORED_FIELDS;
  }

  public String[] getDocValueFields() {
    return DOC_VALUE_FIELDS;
  }

  @Override
  public String[] getDocSourceFields() {
    return ArrayUtils.EMPTY_STRING_ARRAY;
  }

  public String[] getOrigins() {
    return new String[] {};
  }

  public String[] getNatures() {
    return new String[] {};
  }

  public String[] getHighlightFields() {
    return HIGHLIGHT_FIELDS;
  }

  public SuggestResponse transform(SearchResponse<?> response, String searchText) {
    SuggestResponse suggestResponse = new SuggestResponse();

    long executionTime = response.took();
    long totalResultNumber = response.hits().total().value();

    List<SuggestValue> values = new ArrayList<>();
    for (Hit<?> hit : response.hits().hits()) {
      String nature = "";
      if (hit.fields().get(EsField.NATURE.getEsFieldName()) != null) {
        nature = hit.fields().get(EsField.NATURE.getEsFieldName()).to(List.class).getFirst().toString();
      }

      String origin = "";
      if (hit.fields().get(EsField.ORIGINE.getEsFieldName()) != null) {
        origin = hit.fields().get(EsField.ORIGINE.getEsFieldName()).to(List.class).getFirst().toString();
      }
      String textTitle = "";

      if (hit.fields().get(EsField.TITRE_LONG.getEsFieldName()) != null) {
        textTitle = hit.fields().get(EsField.TITRE_LONG.getEsFieldName()).to(List.class).getFirst().toString();
      } else if (hit.fields().get(EsField.TITRE_SEARCH.getEsFieldName()) != null) {
        textTitle = hit.fields().get(EsField.TITRE_SEARCH.getEsFieldName()).to(List.class).getFirst().toString();
      }

      Date dateJour = new Date();
      Double score = hit.score();
      SuggestValue suggestValue = new SuggestValue();
      if (score != null && !Double.isNaN(score)) {
        suggestValue.setScore(score.floatValue());
      }
      getIdAndLabel(hit, searchText, suggestValue);
      suggestValue.setNature(nature);
      suggestValue.setOrigin(origin);
      suggestValue.setLabel(suggestValue.getLabel() + " - " + textTitle);
      suggestValue.setCategorie(SuggestCategory.SECTION);

      computeDate(hit, dateJour, suggestValue);

      values.add(suggestValue);
    }
    suggestResponse.getResults().addAll(values);

    suggestResponse.setExecutionTime(executionTime);
    suggestResponse.setTotalResultNumber(totalResultNumber);

    return suggestResponse;
  }

  /**
   * Calcule et remplit le CID et le TITRE le plus pertinent remonté par le inner hits
   *
   * @param hit
   * @param searchText
   * @param suggestValue
   */
  public void getIdAndLabel(Hit<?> hit, String searchText, SuggestValue suggestValue) {
    Pattern p = Pattern.compile("[a-zA-Z0-9]+");

    Map<String, InnerHitsResult> articlesInnerHits = hit.innerHits();
    if (articlesInnerHits.containsKey(ARTICLES)) {
      InnerHitsResult articlesSearchHits = articlesInnerHits.get(ARTICLES);
      if (!articlesInnerHits.isEmpty()) {
        Hit<JsonData> articlesSearchHit = articlesSearchHits.hits().hits().get(0);
        Map<String, JsonData> fields = articlesSearchHit.fields();
        if (fields.containsKey(EsField.ARTICLE_PATH_CID.getEsFieldName())
          && fields.containsKey(EsField.ARTICLE_PATH_TITLE.getEsFieldName())) {
          List<Object> cids = fields.get(EsField.ARTICLE_PATH_CID.getEsFieldName()).to(List.class);
          List<Object> titles = fields.get(EsField.ARTICLE_PATH_TITLE.getEsFieldName()).to(List.class);

          computeCids(searchText, suggestValue, p, cids, titles);
        }
      }
    }
  }

  private void computeCids(String searchText, SuggestValue suggestValue, Pattern p,
                           List<Object> cids, List<Object> titles) {
    int maxScore = 0;

    if (cids.size() == titles.size()) {
      for (int cpt = 0; cpt < cids.size(); cpt++) {
        String currentCid = (String) cids.get(cpt);
        String currentTitle = (String) titles.get(cpt);
        int score = 0;

        Matcher m = p.matcher(searchText);
        while (m.find()) {
          if (currentTitle.toLowerCase().contains(m.group())) {
            score++;
          }
        }

        if (score >= maxScore) {
          maxScore = score;
          suggestValue.setId(currentCid);
          suggestValue.setLabel(currentTitle);
        }
      }
    }
  }

}
