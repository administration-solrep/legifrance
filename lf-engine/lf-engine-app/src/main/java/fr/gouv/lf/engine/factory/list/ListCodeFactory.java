package fr.gouv.lf.engine.factory.list;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FieldAndFormat;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.LegiFacet;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.engine.api.model.request.list.CodeListRequest;
import fr.gouv.lf.engine.api.model.response.list.CodeListResponse;
import fr.gouv.lf.engine.api.model.response.list.CodeListResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.transformer.ListTransformer;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;

public class ListCodeFactory {

  private static final SupplyFilter SUPPLY = SupplyFilter.CODE_LIST;
  private static final String[] STORED_FIELDS = new String[] {};
  private static final String[] DOC_VALUE_FIELDS = new String[] { "id", "cid",
    EsField.TITRE_LONG.getEsFieldName(), "etat", "dateDebut", "dateFin", "dateDerniereModif" };

  private ListCodeFactory() {
  }

  private static class ListCodeFactoryHolder {
    private static final ListCodeFactory INSTANCE = new ListCodeFactory();

    private ListCodeFactoryHolder() {
    }
  }

  public static ListCodeFactory getInstance() {
    return ListCodeFactoryHolder.INSTANCE;
  }

  public SearchRequest build(CodeListRequest request, int originalPageSize) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(SUPPLY.getIndexes());

    if(request.getPageSize() == 0) {
      buildAggregation(searchRequest, originalPageSize);
    }
    buildFields(searchRequest);
    buildQuery(searchRequest, request);
    addPagination(searchRequest, request);

    return searchRequest.build();
  }

  private void buildAggregation(SearchRequest.Builder sourceBuilder, int originalPageSize) {
    sourceBuilder.aggregations(
      LegiFacet.LEGAL_STATUS.getName(),
      a -> a.terms(ta -> ta.field(LegiFacet.LEGAL_STATUS.getField())));
    sourceBuilder.aggregations(
      CodeFacet.NOM_CODE.getName(),
      a -> a.terms(ta -> ta
        .field(CodeFacet.NOM_CODE.getField())
        .size(originalPageSize)));
  }

  public CodeListResponse transform(SearchResponse<CodeListResult> esResponse, List<String> pdfFileNames) {
    CodeListResponse response = new CodeListResponse();
    List<CodeListResult> results = new ArrayList<>();
    for (Hit<CodeListResult> sh : esResponse.hits().hits()) {
      CodeListResult result = ListTransformer.transformCode(sh);
      if(pdfFileNames != null) {
        pdfFileNames.add(result.getId() + ".pdf");
      }
      results.add(result);
    }

    response.setExecutionTime(esResponse.took());
    response.setTotalResultNumber(esResponse.hits().total().value());
    response.getResults().addAll(results);

    if (esResponse.aggregations() != null) {
      for (Entry<String, Aggregate> agg : esResponse.aggregations().entrySet()) {
        if (agg.getKey().equals(LegiFacet.LEGAL_STATUS.getName())) {
          response.setStates(AbstractSearchFactory.createFacet(agg.getValue(),
            LegiFacet.LEGAL_STATUS.getField(), null));
        } else if (agg.getKey().equals(CodeFacet.NOM_CODE.getName())) {
          response.setCodeNames(
            AbstractSearchFactory.createFacet(agg.getValue(), CodeFacet.NOM_CODE.getField(), null));
        }
      }
    }

    return response;
  }

  private void buildFields(SearchRequest.Builder sourceBuilder) {

    sourceBuilder.storedFields(Arrays.asList(STORED_FIELDS));

    sourceBuilder.docvalueFields(Arrays.stream(DOC_VALUE_FIELDS).map(str -> FieldAndFormat.of(faf -> faf.field(str))).toList());

    sourceBuilder.source(sc -> sc.fetch(false));
  }

  private void buildQuery(SearchRequest.Builder sourceBuilder, CodeListRequest request) {
    BoolQuery.Builder query = new BoolQuery.Builder();
    addFilter(query, SUPPLY.getNatures(), EsField.NATURE.getEsFieldName());
    addFilter(query, SUPPLY.getOrigins(), EsField.ORIGINE.getEsFieldName());

    String codeName = request.getCodeName();
    if (StringUtils.isNotBlank(codeName)) {
      query.must(
        QueryBuilderUtils
          .buildSimpleQueryStringQueryWithCommonsFlag(
            Arrays.asList(EsField.TITRE_LONG_AUTOCOMPLETION.getEsFieldName(),
              EsField.TITRE_LONG_SEARCH.getEsFieldName()),
            codeName, Operator.And)
      );
    }

    List<EtatJuridique> states = request.getStates();
    if (!states.isEmpty()) {
      query.must(
        QueryUtil.getInstance()
          .buildShouldTermsQuery(states.stream().map(EtatJuridique::name)
              .toList().toArray(new String[states.size()]),
            "etat").build()._toQuery());
    }

    sourceBuilder.query(query.build()._toQuery());
  }

  private void addPagination(SearchRequest.Builder sourceBuilder, CodeListRequest request) {
    int pageNumber = request.getPageNumber();
    int pageSize = request.getPageSize();
    QueryUtil.getInstance().buildPagination(sourceBuilder, pageNumber, pageSize);
  }

  private void addFilter(BoolQuery.Builder query, String[] items, String esField) {
    Query termQuery = QueryBuilderUtils.buildTermsCriteria(Arrays.asList(items), esField);
    if (termQuery != null) {
      query.filter(termQuery);
    }
  }

}
