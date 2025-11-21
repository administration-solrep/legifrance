package fr.gouv.lf.engine.factory.list;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.DateRangeQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.ListLODAFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.commons.impl.enums.sort.LODAListSort;
import fr.gouv.lf.engine.api.model.request.list.LODAListRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.LODAListResponse;
import fr.gouv.lf.engine.api.model.response.list.LODAListResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.service.SortUtil;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;

public class ListLODAFactory {

  private static final SupplyFilter SUPPLY = SupplyFilter.LODA_LIST;

  // @formatter:off
  static final String[] INCLUDE_FIELDS = new String[] {
    EsField.DOSSIERS_LEGISLATIFS.getEsFieldName(),
    EsField.ID.getEsFieldName(),
    EsField.CID.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(),
    EsField.ETAT.getEsFieldName(),
    EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName(),
    EsField.DATE_DERNIERE_MODIF.getEsFieldName()};
  static final String[] EXCLUDE_FIELDS = ArrayUtils.EMPTY_STRING_ARRAY;
  // @formatter:on

  private ListLODAFactory() {
  }

  private static class ListLODAFactoryHolder {
    private static final ListLODAFactory INSTANCE = new ListLODAFactory();

    private ListLODAFactoryHolder() {
    }
  }

  public static ListLODAFactory getInstance() {
    return ListLODAFactoryHolder.INSTANCE;
  }

  public SearchRequest build(LODAListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(SUPPLY.getIndexes());

    buildFields(searchRequest);

    buildQuery(searchRequest, request);
    if(request.getPageSize() == 0) {
      buildAggregation(searchRequest);
    }

    addPagination(searchRequest, request);

    addSort(searchRequest, request);

    return searchRequest.build();
  }

  private void buildAggregation(SearchRequest.Builder sourceBuilder) {
    Aggregation aggLegalStatus = Aggregation.of(a -> a.terms(t -> t.field(ListLODAFacet.LEGAL_STATUS.getField())));

    sourceBuilder.aggregations(ListLODAFacet.LEGAL_STATUS.getName(), aggLegalStatus);

    Aggregation aggNature = Aggregation.of(a -> a.terms(t -> t.field(ListLODAFacet.NATURE.getField()).size(20)));

    sourceBuilder.aggregations(ListLODAFacet.NATURE.getName(), aggNature);
  }

  public LODAListResponse transform(SearchResponse<LODAListResult> esResponse) {
    LODAListResponse response = new LODAListResponse();
    List<LODAListResult> results = new ArrayList<>();
    for (Hit<LODAListResult> sh : esResponse.hits().hits()) {
      results.add(sh.source());
    }

    response.setExecutionTime(esResponse.took());
    response.setTotalResultNumber(esResponse.hits().total().value());
    response.getResults().addAll(results);

    if (esResponse.aggregations() != null) {
      for (Entry<String, Aggregate> agg : esResponse.aggregations().entrySet()) {
        if (agg.getKey().equals(ListLODAFacet.LEGAL_STATUS.getName())) {
          Facet legalStatus = AbstractSearchFactory.createFacet(agg.getValue(),
            ListLODAFacet.LEGAL_STATUS.getField(), null);
          response.setLegalStatus(legalStatus);
        } else if (agg.getKey().equals(ListLODAFacet.NATURE.getName())) {
          Facet natures = AbstractSearchFactory.createFacet(agg.getValue(),
            ListLODAFacet.NATURE.getField(), LODANature.class);
          response.setNatures(natures);
        }
      }
    }

    return response;
  }

  private void buildFields(SearchRequest.Builder sourceBuilder) {
    sourceBuilder.source(sc -> sc.filter(sf -> sf.includes(Arrays.asList(INCLUDE_FIELDS)).excludes(Arrays.asList(EXCLUDE_FIELDS))));
  }

  private void buildQuery(SearchRequest.Builder sourceBuilder, LODAListRequest request) {
    BoolQuery.Builder query = new BoolQuery.Builder();

    addImplicitNaturesCriteria(query);

    addImplicitOriginsCriteria(query);

    List<LODANature> natures = request.getNatures();
    List<EtatJuridique> legalStatus = request.getLegalStatus();
    DatePeriod publicationDate = request.getPublicationDate();
    DatePeriod signatureDate = request.getSignatureDate();

    DateRangeQuery.Builder signatureQuery = QueryUtil.getInstance().buildDatePeriodCriteria(signatureDate, "dateTexte");
    if (signatureQuery != null) {
      query.must(signatureQuery.build()._toRangeQuery()._toQuery());
    }

    DateRangeQuery.Builder publicationQuery = QueryUtil.getInstance()
      .buildDatePeriodCriteria(publicationDate, "datePubli");
    if (publicationQuery != null) {
      query.must(publicationQuery.build()._toRangeQuery()._toQuery());
    }

    if (!natures.isEmpty()) {
      List<String> lstNatures = natures.stream().map(LODANature::name).toList();
      query.must(QueryUtil.getInstance()
        .buildShouldTermsQuery(lstNatures.toArray(new String[natures.size()]), "nature").build()._toQuery());
    }

    if (!legalStatus.isEmpty()) {
      query.must(QueryUtil.getInstance().buildShouldTermsQuery(
          legalStatus.stream().map(EtatJuridique::name).toList().toArray(new String[legalStatus.size()]),
          "etat"
        ).build()._toQuery()
      );
    }

    sourceBuilder.query(query.build()._toQuery());
  }

  private void addPagination(SearchRequest.Builder sourceBuilder, LODAListRequest request) {
    int pageNumber = request.getPageNumber();
    int pageSize = request.getPageSize();
    QueryUtil.getInstance().buildPagination(sourceBuilder, pageNumber, pageSize);
  }

  private void addSort(SearchRequest.Builder sourceBuilder, LODAListRequest request) {
    LODAListSort sort = request.getSort();
    if (sort != null) {
      QueryUtil.getInstance().buildSort(sourceBuilder, SortUtil.getInstance().buildSort(sort));
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    LODAListSort secondSort = request.getSecondSort();
    if(sort!=null && secondSort!=null) {
      QueryUtil.getInstance().buildSort(sourceBuilder, SortUtil.getInstance().buildSort(secondSort));
    }
  }

  private void addImplicitOriginsCriteria(BoolQuery.Builder query) {
    BoolQuery.Builder originQuery = QueryUtil.getInstance().buildOriginsCriteria(SUPPLY.getOrigins());
    if (originQuery != null) {
      query.must(originQuery.build()._toQuery());
    }
  }

  private void addImplicitNaturesCriteria(BoolQuery.Builder query) {
    BoolQuery.Builder natureQuery = QueryUtil.getInstance().buildNaturesCriteria(SUPPLY.getNatures());
    if (natureQuery != null) {
      query.must(natureQuery.build()._toQuery());
    }
  }

}
