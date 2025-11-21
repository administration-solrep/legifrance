package fr.gouv.lf.engine.factory.search.legi;

import java.util.*;

import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.fond.ResultConfiguration;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.FilterAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.NestedAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;

public class CodeReleaseDateFactory extends LegiReleaseDateFactory {

  /**
   * Constructeur privé
   */
  private CodeReleaseDateFactory() {
      // NOP
  }

  private static class CodeReleaseDateSearchFactoryHolder {
      private CodeReleaseDateSearchFactoryHolder() {
        // NOP
      }

      private static final CodeReleaseDateFactory instance = new CodeReleaseDateFactory();
  }

  public static CodeReleaseDateFactory getInstance() {
      return CodeReleaseDateSearchFactoryHolder.instance;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
      List<Facet> facets = new ArrayList<>();

      if (agg.isSterms() && key.equals(CodeFacet.NOM_CODE.getName())) {
        Map<String, Integer> map = new HashMap<>();

        for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
            map.put(bucket.key().stringValue(), (int) bucket.docCount());
        }
        Facet facet = new Facet();
        facet.setFacetElem(CodeFacet.NOM_CODE.toString());
        facet.setField(CodeFacet.NOM_CODE.getField());
        facet.setValues(map);

        facets.add(facet);
      } else if(key.equals("nestedarticles")){
            NestedAggregate nestedArticlesAggregation = agg.nested();

            FilterAggregate filterArticlesAggregation = nestedArticlesAggregation.aggregations()
                    .get("filterarticles").filter();

            StringTermsAggregate etatArticleAggregation = filterArticlesAggregation.aggregations()
                    .get(CodeFacet.ARTICLE_LEGAL_STATUS.getName()).sterms();

            Facet facet = createFacetBasedOnEnumConstants(etatArticleAggregation._toAggregate(),
                    CodeFacet.ARTICLE_LEGAL_STATUS, EtatJuridique.class);
            facet.setTotalElement(filterArticlesAggregation.docCount());
            facets.add(facet);
      }

      return facets;
  }

  @Override
  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
      return new ArrayList<>();
  }

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse, Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses2, long totalHits, LinkedHashMap<String, List<String>> cachedFacets) {
      return null;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets) {
      return null;
  }

}
