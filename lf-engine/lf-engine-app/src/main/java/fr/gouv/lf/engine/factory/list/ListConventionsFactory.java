package fr.gouv.lf.engine.factory.list;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FieldAndFormat;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.TextesBase;
import fr.gouv.lf.commons.core.enums.facet.ListConventionsFacet;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.commons.impl.enums.sort.ConventionsListSort;
import fr.gouv.lf.engine.api.model.request.list.ConventionsListRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.ConventionsListResponse;
import fr.gouv.lf.engine.api.model.response.list.ConventionsListResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.service.SortUtil;
import fr.gouv.lf.engine.transformer.ListTransformer;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.util.QueryBuilderUtils;

public class ListConventionsFactory {

  private static final SupplyFilter SUPPLY = SupplyFilter.KALI_TEXT;
  private static final String[] STORED_FIELDS = new String[] {};
  private static final String[] DOC_VALUE_FIELDS = new String[] { "id", "cid", "conteneurs.numero",
        EsField.TITRE_LONG.getEsFieldName(), "etat", "conteneurs.cid", EsField.DESCRIPTION_FUSION_HTML.getEsFieldName()};

  private ListConventionsFactory() {
  }

  private static class ListConventionsFactoryHolder {
      private static final ListConventionsFactory INSTANCE = new ListConventionsFactory();

      private ListConventionsFactoryHolder() {
      }
  }

  public static ListConventionsFactory getInstance() {
      return ListConventionsFactoryHolder.INSTANCE;
  }

  public SearchRequest build(ConventionsListRequest request) {
	  SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(SUPPLY.getIndexes());

      buildFields(searchRequest);

      buildQuery(searchRequest, request);

      buildAggregation(searchRequest,request);

      addPagination(searchRequest, request);

      addSort(searchRequest, request);

      searchRequest.trackTotalHits(th -> th.enabled(true));

      return searchRequest.build();
  }

  private void buildAggregation(SearchRequest.Builder sourceBuilder, ConventionsListRequest request) {

        sourceBuilder.aggregations(
        		ListConventionsFacet.TEXTE_BASE.getName(),
        		a -> a.terms(ta -> ta
        				.field(ListConventionsFacet.TEXTE_BASE.getField())
        				.include(ti -> ti.terms(List.of(TextesBase.TEXTE_BASE.name())))
        				.size(500)
        				.shardSize(5000)
        				));

      if (request.getPageSize() == 0){
    	  sourceBuilder.aggregations(
    			  	ListConventionsFacet.LEGAL_STATUS.getName(),
          			a -> a.terms(ta -> ta
          				.field(ListConventionsFacet.LEGAL_STATUS.getField())
          				));
    	  sourceBuilder.aggregations(
    			  ListConventionsFacet.MOTS_CLES.getName(),
    			  a -> a.terms(ta -> ta
    					.field(ListConventionsFacet.MOTS_CLES.getField())
          				.size(500)
          				.shardSize(5000)
    					  ));

              }
	}

  public ConventionsListResponse transform(SearchResponse<ConventionsListResponse> esResponse, List<String> pdfFileNames) {
      ConventionsListResponse response = new ConventionsListResponse();
      List<ConventionsListResult> results = new ArrayList<>();
      for (Hit<ConventionsListResponse> sh : esResponse.hits().hits()) {
        ConventionsListResult result = ListTransformer.transformConvention(sh);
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
          if (agg.getKey().equals(ListConventionsFacet.LEGAL_STATUS.getName())) {
            Facet legalStatus = AbstractSearchFactory.createFacet(agg.getValue(),
                ListConventionsFacet.LEGAL_STATUS.getField(), null);
            response.setLegalStatus(legalStatus);
          } else if (agg.getKey().equals(ListConventionsFacet.MOTS_CLES.getName())) {
            Facet motsCles = AbstractSearchFactory.createFacet(agg.getValue(),
                ListConventionsFacet.MOTS_CLES.getField(), null);
            response.setMoteCles(motsCles);
          } else if (agg.getKey().equals(ListConventionsFacet.TEXTE_BASE.getName())) {
            Facet typeTexte = AbstractSearchFactory.createFacet(agg.getValue(),
                ListConventionsFacet.TEXTE_BASE.getField(), null);
            response.setTypeTexte(typeTexte);
          }
        }
      }

      return response;
  }

  private void buildFields(SearchRequest.Builder sourceBuilder) {
	  sourceBuilder.storedFields(Arrays.asList(STORED_FIELDS));

	  sourceBuilder.docvalueFields(Arrays.asList(DOC_VALUE_FIELDS).stream().map(str -> FieldAndFormat.of(faf -> faf.field(str))).toList());

	  sourceBuilder.source(sc -> sc.fetch(false));
  }

  private void buildQuery(SearchRequest.Builder sourceBuilder, ConventionsListRequest request) {
      BoolQuery.Builder query = new BoolQuery.Builder();

      addImplicitNaturesCriteria(query);

      addImplicitOriginsCriteria(query);

      addIdccCriteria(query, request.getIdcc());

      addTitreCriteria(query, request.getTitre());

      addLegalStatusCriteria(query, request.getLegalStatus());

      addTextTypeCriteria(query,request.getTextesBase());

      addKeyWordsCriteria(query, request.getKeyWords());

      sourceBuilder.query(query.build()._toQuery());
  }

  private void addKeyWordsCriteria(BoolQuery.Builder query, List<String> keyWords) {
      if (!keyWords.isEmpty()) {
        query.must(QueryUtil.getInstance().buildShouldTermsQuery(
              keyWords.toArray(new String[keyWords.size()]), EsField.MOTS_CLES.getEsFieldName()).build()._toQuery());
      }

  }

  private void addLegalStatusCriteria(BoolQuery.Builder query, List<EtatJuridique> legalStatus) {
      if (!legalStatus.isEmpty()) {
        query.must(QueryUtil.getInstance()
              .buildShouldTermsQuery(legalStatus.stream().map(EtatJuridique::name)
                    .collect(Collectors.toList()).toArray(new String[legalStatus.size()]),
                    "etat").build()._toQuery()
        );
      }

  }

  private void addTextTypeCriteria(BoolQuery.Builder query,List<TextesBase> textesBase) {
    if (!textesBase.isEmpty()) {
      query.must(QueryUtil.getInstance()
          .buildShouldTermsQuery(textesBase.stream().map(TextesBase::name)
              .collect(Collectors.toList()).toArray(new String[textesBase.size()]),
              "typeTexte").build()._toQuery()
      );
    }
  }

  private void addIdccCriteria(BoolQuery.Builder query, String idcc) {
      if (StringUtils.isNoneBlank(idcc)) {
    	query.must(q -> q.term(tq -> tq.field("conteneurs.numero").value(idcc)));
      }
  }

  private void addTitreCriteria(BoolQuery.Builder query, String titre) {
      if (StringUtils.isNoneBlank(titre)) {
        query.must(QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
                    EsField.TITRE_LONG_SEARCH.getEsFieldName(), titre, Operator.And)
        );
      }

  }

  private void addPagination(SearchRequest.Builder sourceBuilder, ConventionsListRequest request) {
      int pageNumber = request.getPageNumber();
      int pageSize = request.getPageSize();
      QueryUtil.getInstance().buildPagination(sourceBuilder, pageNumber, pageSize);
  }

  private void addSort(SearchRequest.Builder sourceBuilder, ConventionsListRequest request) {
      ConventionsListSort sort = request.getSort();
      if (sort != null) {
        QueryUtil.getInstance().buildSort(sourceBuilder, SortUtil.getInstance().buildSort(sort));
      } else {
        QueryUtil.getInstance().buildSort(sourceBuilder,
              SortUtil.getInstance().buildSort(ConventionsListSort.DATE_UPDATE));
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      ConventionsListSort secondSort = request.getSecondSort();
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
