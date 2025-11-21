package fr.gouv.lf.search.builder.loda;

import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.search.builder.defaut.DefaultRequestAndQueryBuilder;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.collections.MapUtils;

import java.util.List;
import java.util.Map;

public class LegiStateRequestAndQueryBuilder extends DefaultRequestAndQueryBuilder {

  public LegiStateRequestAndQueryBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public RequestItem.Builder generateSearchRequest(EnumFacet facet) {

    RequestItem.Builder searchRequest = super.generateSearchRequest(facet);

    if (!forAllFondsSearch && TypePagination.ARTICLE.equals(recherche.getTypePagination())) {
      RequestItem sr = searchRequest.build();
      return new RequestItem.Builder().header(sr.header()).body(getMultiSearchBodyBuilderFromMSB(sr.body()).from(0).build());
    }
    return searchRequest;
  }

  @Override
  public Map<String, Map<ResultConfiguration, RequestItem.Builder>> generateSearchPartRequest(List<String> ids) {
    Map<String, Map<ResultConfiguration, RequestItem.Builder>> idAssociatedRequestMap = super.generateSearchPartRequest(ids);
    if (!forAllFondsSearch && TypePagination.ARTICLE.equals(recherche.getTypePagination()) && MapUtils.isNotEmpty(idAssociatedRequestMap) && idAssociatedRequestMap.size() == 1) {
      RequestItem.Builder searchRequest = idAssociatedRequestMap.get(ids.getFirst()).get(ResultConfiguration.ARTICLES_LEGI);
      if (searchRequest != null) {
        RequestItem sr = searchRequest.build();
        idAssociatedRequestMap.get(ids.getFirst()).put(
          ResultConfiguration.ARTICLES_LEGI, new RequestItem.Builder()
            .header(sr.header())
            .body(getMultiSearchBodyBuilderFromMSB(sr.body()).from(getFrom()).size(getSize()).build())
        );
      }
    }
    return idAssociatedRequestMap;
  }

}
