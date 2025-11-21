package fr.gouv.lf.engine.factory.suggest;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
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
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

import static fr.gouv.lf.search.enums.Boost.SUGGEST_PATH_TITLE_AUTO_COMPIITION_TIT;

public class DocumentsDitsSuggestFactory extends AbstractSuggestFactory {

  private static final String[] STORED_FIELDS = new String[] {};

  private static final String[] DOC_VALUE_FIELDS = new String[] { EsField.CID.getEsFieldName(),
    EsField.ORIGINE.getEsFieldName(), EsField.NATURE.getEsFieldName(), EsField.TITRE_LONG.getEsFieldName(),
    EsField.DATE_DEBUT.getEsFieldName(), EsField.DATE_FIN.getEsFieldName(), EsField.APPELLATIONS.getEsFieldName() };

  private static final Map<String, String[]> NATURE_ORIGIN_CROSS_FILTER;

  private static final EsIndexEnum[] INDEX_TYPES_JORF = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_JORF_COMPUTED };
  private static final EsIndexEnum[] INDEX_TYPES_LEGI = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_LEGI_COMPUTED };

  private static final String[] HIGHLIGHT_FIELDS = new String[] {
    EsField.APPELLATIONS_SUGGEST.getEsFieldName() };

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
    map.put("JORF", new String[] { "DECRET", "LOI", "ORDONNANCE" });

    NATURE_ORIGIN_CROSS_FILTER = Collections.unmodifiableMap(map);
  }

  /**
   * Constructeur privé
   */
  private DocumentsDitsSuggestFactory() {
    // NOP
  }

  private static class DocumentsDitsSuggestFactoryHolder {
    private DocumentsDitsSuggestFactoryHolder() {
      // NOP
    }

    private static final DocumentsDitsSuggestFactory INSTANCE = new DocumentsDitsSuggestFactory();
  }

  public static DocumentsDitsSuggestFactory getInstance() {
    return DocumentsDitsSuggestFactory.DocumentsDitsSuggestFactoryHolder.INSTANCE;
  }

  public void buildQuery(SearchRequest.Builder sourceBuilder, SuggestSupplyRequest request) {
    BoolQuery.Builder query = buildSuggestDocumentsDitsQuery(request.getSearchText());

    query = buildSupplyQuery(request.getSupplies(), query);

    if (query.hasClauses()) {
      sourceBuilder.query(query.build()._toQuery());
    }
  }

  public void buildAggregation(SearchRequest.Builder sourceBuilder) {
    // NOP
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return new EsIndexEnum[] {};
  }
  public EsIndexEnum[] getIndexTypes(String fond) {
    if(fond.equals("legi") || fond.equals("all"))
      return INDEX_TYPES_LEGI;
    else
      return INDEX_TYPES_JORF;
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

  private BoolQuery.Builder buildSuggestDocumentsDitsQuery(String searchValue) {
    BoolQuery.Builder query = new BoolQuery.Builder();

    // query for field
    MatchQuery matchQuery = MatchQuery.of(mq -> mq
      .field(EsField.APPELLATIONS_SUGGEST.getEsFieldName())
      .boost(SUGGEST_PATH_TITLE_AUTO_COMPIITION_TIT.getWeight())
      .query(searchValue)
      .operator(Operator.And));

    // must match the searchvalue on filed
    query.must(matchQuery._toQuery());

    // query for origin and nature
    BoolQuery.Builder queryNatureOrigin = new BoolQuery.Builder();
    for (Map.Entry<String, String[]> entry : NATURE_ORIGIN_CROSS_FILTER.entrySet()) {
      BoolQuery.Builder boolQuery = new BoolQuery.Builder();
      // must match origin
      boolQuery.must(TermQuery.of(tq -> tq
        .field(EsField.ORIGINE.getEsFieldName()).value(entry.getKey()))._toQuery()
      );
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

    return query;
  }

  public String getLabel(Hit<?> hit) {
    String label = hit.fields().get(EsField.APPELLATIONS.getEsFieldName()).to(List.class).getFirst().toString();

    // Remplace le libelle affiché par l'appellation highlighté s'il existe
    if (hit.highlight() != null && hit.highlight().containsKey(EsField.APPELLATIONS_SUGGEST.getEsFieldName())) {
      List<String> highlightField = hit.highlight()
        .get(EsField.APPELLATIONS_SUGGEST.getEsFieldName());
      if (!highlightField.isEmpty()) {
        label = ResponseTransformer.computeMarkHighlight(highlightField.getFirst());
      }
    }
    label = label.replace("<strong>","").replace("</strong>","");

    return label;
  }

  public SuggestResponse transform(SearchResponse<?> response) {
    SuggestResponse suggestResponse = new SuggestResponse();

    HitsMetadata<?> hits = response.hits();

    long executionTime = response.took();

    long totalResultNumber = response.hits().total().value();

    List<SuggestValue> values = new ArrayList<>();
    extracteSuggestValuesFromHits(hits, values);
    suggestResponse.getResults().addAll(values);
    suggestResponse.setExecutionTime(executionTime);
    suggestResponse.setTotalResultNumber(totalResultNumber);

    return suggestResponse;
  }

  private void extracteSuggestValuesFromHits(HitsMetadata<?> hits, List<SuggestValue> values) {

    for (Hit<?> hit : hits.hits()) {

      String id = hit.fields().get(EsField.CID.getEsFieldName()) == null ? ""
        : hit.fields().get(EsField.CID.getEsFieldName()).to(List.class).getFirst().toString();
      if (StringUtils.isBlank(id)) {
        id = hit.id();
      }
      String label = getLabel(hit)!=null ? "\""+ getLabel(hit) +"\" : " +
        hit.fields().get(EsField.TITRE_LONG.getEsFieldName()).to(List.class).getFirst().toString()
        :hit.fields().get(EsField.TITRE_LONG.getEsFieldName()).to(List.class).getFirst().toString();
      String nature = null;
      if (hit.fields().get(EsField.NATURE.getEsFieldName()) != null) {
        nature = hit.fields().get(EsField.NATURE.getEsFieldName()).to(List.class).getFirst().toString();
      }
      String origin = hit.fields().get(EsField.ORIGINE.getEsFieldName()).to(List.class).getFirst().toString();
      List<String> appellations = new ArrayList<>();
      if (hit.fields().get(EsField.APPELLATIONS.getEsFieldName()) != null) {
        for(Object a : hit.fields().get(EsField.APPELLATIONS.getEsFieldName()).to(List.class)) {
          appellations.add(a.toString());
        }
      }

      Date dateJour = new Date();
      Double score = hit.score();
      SuggestValue suggestValue = new SuggestValue();
      if (score != null && !Double.isNaN(score)) {
        suggestValue.setScore(score.floatValue());
      }
      suggestValue.setId(id);
      suggestValue.setLabel(label);
      suggestValue.setAppellations(appellations);
      suggestValue.setNature(nature);
      suggestValue.setOrigin(origin);
      suggestValue.setCategorie(SuggestCategory.DOCUMENT_DIT);

      computeDate(hit, dateJour, suggestValue);
      values.add(suggestValue);
    }
  }
}
