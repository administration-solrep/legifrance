package fr.gouv.lf.engine.factory.suggest;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import fr.gouv.lf.commons.core.enums.SuggestCategory;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestValue;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.Boost;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.Map.Entry;

import static fr.gouv.lf.search.enums.Boost.SUGGEST_PATH_TITLE_AUTO_COMPIITION_TIT;

public class TitleSuggestFactory extends AbstractSuggestFactory {

  private static final String[] STORED_FIELDS = new String[] {};

  private static final String[] DOC_VALUE_FIELDS = new String[] { EsField.CID.getEsFieldName(),
    EsField.ORIGINE.getEsFieldName(), EsField.NATURE.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(), EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName() };

  private static final Map<String, String[]> NATURE_ORIGIN_CROSS_FILTER;

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_JORF_COMPUTED, EsIndexEnum.DATA_NEXT_JURI,
    EsIndexEnum.DATA_NEXT_KALI_TEXT, EsIndexEnum.DATA_NEXT_KALI_CONT,
    EsIndexEnum.DATA_NEXT_LEGI_COMPUTED, EsIndexEnum.DATA_NEXT_CIRCULAIRE,
    EsIndexEnum.DATA_NEXT_ACCORD };

  private static final String[] HIGHLIGHT_FIELDS = new String[] {
    EsField.TITRE_LONG.getEsFieldName() };

  static {
    Map<String, String[]> map = new HashMap<>();
    map.put("CIRC", null);
    map.put("ACCO", null);
    map.put("CNIL", null);
    map.put("JUFI", null);
    map.put("JURI", null);
    map.put("CONSTIT", null);
    map.put("CETAT", null);
    map.put("KALI", null);
    map.put("LEGI",
      new String[] { "CODE", "LOI", "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME",
        "ORDONNANCE", "DECRET_LOI", "DECRET", "ARRETE", "CONSTITUTION", "DECISION",
        "CONVENTION", "DECLARATION" });
    map.put("JORF", new String[] { "DECRET", "LOI", "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME", "ORDONNANCE",
      "ARRETE", "DELIBERATION" });

    NATURE_ORIGIN_CROSS_FILTER = Collections.unmodifiableMap(map);
  }

  /**
   * Constructeur privé
   */
  private TitleSuggestFactory() {
    // NOP
  }

  private static class SimpleSuggestFactoryHolder {
    private SimpleSuggestFactoryHolder() {
      // NOP
    }

    private static final TitleSuggestFactory instance = new TitleSuggestFactory();
  }

  public static TitleSuggestFactory getInstance() {
    return SimpleSuggestFactoryHolder.instance;
  }

  public void buildQuery(SearchRequest.Builder sourceBuilder, SuggestSupplyRequest request) {
    BoolQuery.Builder query = buildSuggestTitleQuery(request.getSearchText());

    query = buildSupplyQuery(request.getSupplies(), query);

    if (query.hasClauses()) {
      sourceBuilder.query(query.build()._toQuery());
    }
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

  private BoolQuery.Builder buildSuggestTitleQuery(String searchValue) {
    BoolQuery.Builder query = new BoolQuery.Builder();

    // Field natureNumber
    BoolQuery.Builder queryNatureNumber = new BoolQuery.Builder();
    queryNatureNumber.should(TermQuery.of(tq -> tq
      .field(EsField.NATURE_NUMERO.getEsFieldName()).value(searchValue))._toQuery());
    queryNatureNumber.should(TermQuery.of(tq -> tq
      .field(EsField.TEXTE_NATURE_NUMERO.getEsFieldName()).value(searchValue))._toQuery());

    // should (with a big boost)
    query.should(queryNatureNumber.boost(Boost.SUGGEST_TITLE_NATURE_NUMBER.getWeight()).build()._toQuery());

    // query for field
    MultiMatchQuery matchQuery = MultiMatchQuery.of(mmq -> mmq
      .fields(List.of(EsField.TITRE_LONG_AUTOCOMPLETION.getEsFieldName(),EsField.TITRE_LONG_SEARCH.getEsFieldName()))
      .query(searchValue)
      .boost(SUGGEST_PATH_TITLE_AUTO_COMPIITION_TIT.getWeight())
      .type(TextQueryType.CrossFields)
      .operator(Operator.And)
    );

    // must match the searchvalue on filed
    query.must(matchQuery._toQuery());

    // query for origin and nature
    BoolQuery.Builder queryNatureOrigin = new BoolQuery.Builder();
    for (Entry<String, String[]> entry : NATURE_ORIGIN_CROSS_FILTER.entrySet()) {
      BoolQuery.Builder boolQuery = new BoolQuery.Builder();
      // must match origin
      boolQuery.must(TermQuery.of(tq -> tq
        .field(EsField.ORIGINE.getEsFieldName()).value(entry.getKey()))._toQuery());
      // must match nature
      BoolQuery.Builder natureQuery = QueryUtil.getInstance()
        .buildShouldTermsQuery(entry.getValue(), EsField.NATURE.getEsFieldName());
      if (natureQuery != null) {
        boolQuery.must(natureQuery.build()._toQuery());
      }

      // should match one of query builded here
      queryNatureOrigin.should(boolQuery.build()._toQuery());
    }

    // must match origin and nature query
    query.must(queryNatureOrigin.build()._toQuery());

    query.mustNot(RegexpQuery.of(rq -> rq
      .field(EsField.NOR.getEsFieldName()).value("[A-Z]{4}[0-9]{7}[ZFH]"))._toQuery());
    return query;
  }

  public String getLabel(Hit<?> hit) {
    String label = hit.fields().get(EsField.TITRE_LONG.getEsFieldName()).to(List.class).getFirst().toString();

    // Remplace le titre par le highlightTitre s'il existe
    if (hit.highlight() != null) {
      if(hit.highlight().containsKey(EsField.TITRE_LONG_AUTOCOMPLETION.getEsFieldName())) {
        List<String> highlightField = hit.highlight().get(EsField.TITRE_LONG_AUTOCOMPLETION.getEsFieldName());
        if (!highlightField.isEmpty()) {
          label = ResponseTransformer.computeMarkHighlight(highlightField.getFirst());
        }
      } else if(hit.highlight().containsKey(EsField.TITRE_LONG_SEARCH.getEsFieldName())) {
        List<String> highlightField = hit.highlight().get(EsField.TITRE_LONG_SEARCH.getEsFieldName());
        if (!highlightField.isEmpty()) {
          label = ResponseTransformer.computeMarkHighlight(highlightField.getFirst());
        }
      }
    }

    return label;
  }

  public SuggestResponse transform(SearchResponse<?> response) {
    SuggestResponse suggestResponse = new SuggestResponse();

    HitsMetadata<?> hits = response.hits();

    long executionTime = response.took();

    long totalResultNumber = hits.total().value();

    List<SuggestValue> values = new ArrayList<>();
    for (Hit<?> hit : hits.hits()) {
      String id = hit.fields().get(EsField.CID.getEsFieldName()) == null ? ""
        : hit.fields().get(EsField.CID.getEsFieldName()).to(List.class).getFirst().toString();
      if (StringUtils.isBlank(id)) {
        id = hit.id();
      }
      String label = getLabel(hit);
      String nature = null;
      if (hit.fields().get(EsField.NATURE.getEsFieldName()) != null) {
        nature = hit.fields().get(EsField.NATURE.getEsFieldName()).to(List.class).getFirst().toString();
      }
      String origin = hit.fields().get(EsField.ORIGINE.getEsFieldName()).to(List.class).getFirst().toString();

      Date dateJour = new Date();
      Double score = hit.score();
      SuggestValue suggestValue = new SuggestValue();
      if (score != null && !Double.isNaN(score)) {
        suggestValue.setScore(score.floatValue());
      }
      suggestValue.setId(id);
      suggestValue.setLabel(label);
      suggestValue.setNature(nature);
      suggestValue.setOrigin(origin);
      suggestValue.setCategorie(SuggestCategory.TITLE);

      computeDate(hit, dateJour, suggestValue);

      values.add(suggestValue);
    }

    suggestResponse.getResults().addAll(values);

    suggestResponse.setExecutionTime(executionTime);
    suggestResponse.setTotalResultNumber(totalResultNumber);

    return suggestResponse;
  }

}
