package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class SearchTabFactory extends AbstractSearchFactory {

  @Override
  public SearchResult transformResult(Hit<?> sh) {
      SearchResult result = ResponseTransformer.transformText(sh);
      Map<String, List<String>> hf = sh.highlight();

      addPertinentExtract(result, getPertinentExtract(hf));

      return result;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
      SearchResult result = ResponseTransformer.transformText(sh, filteredResponses, totalHits);
      Map<String, List<String>> hf = sh.highlight();

      addPertinentExtract(result, getPertinentExtract(hf));

      return result;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
      // NOP
      return new ArrayList<>();
  }

  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets) {
      // NOP
      return new ArrayList<>();
  }

  protected abstract List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf);

}
