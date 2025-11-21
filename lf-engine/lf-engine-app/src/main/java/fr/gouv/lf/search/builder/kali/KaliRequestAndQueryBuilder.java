package fr.gouv.lf.search.builder.kali;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.search.builder.defaut.DefaultRequestAndQueryBuilder;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.collections.MapUtils;

import java.util.List;
import java.util.Map;

public class KaliRequestAndQueryBuilder extends DefaultRequestAndQueryBuilder {

  public KaliRequestAndQueryBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public RequestItem.Builder generateSearchRequest(EnumFacet facet) {

    RequestItem.Builder searchRequest = super.generateSearchRequest(facet);
    if (TypePagination.ARTICLE.equals(recherche.getTypePagination())) {
      RequestItem sr = searchRequest.build();
      return new RequestItem.Builder().header(sr.header()).body(getMultiSearchBodyBuilderFromMSB(sr.body()).from(0).build());
    }
    return searchRequest;
  }

  @Override
  public SearchRequest.Builder generateSearchRequest() {
    SearchRequest.Builder searchRequest = super.generateSearchRequest();
    if (!forAllFondsSearch && (TypePagination.ARTICLE.equals(recherche.getTypePagination()))) {
      return searchRequest.from(0);
    }
    return searchRequest;
  }

  @Override
  public Map<String, Map<ResultConfiguration, RequestItem.Builder>> generateSearchPartRequest(List<String> ids) {

    Map<String, Map<ResultConfiguration, RequestItem.Builder>> idAssociatedRequestMap = super.generateSearchPartRequest(ids);

    if (MapUtils.isNotEmpty(idAssociatedRequestMap) && idAssociatedRequestMap.size() == 1 && !forAllFondsSearch && TypePagination.ARTICLE.equals(recherche.getTypePagination())) {
      RequestItem.Builder searchRequest = idAssociatedRequestMap.get(ids.getFirst()).get(ResultConfiguration.ARTICLES_KALI);
      if (searchRequest != null) {
        RequestItem sr = searchRequest.build();
        idAssociatedRequestMap.get(ids.getFirst()).put(
          ResultConfiguration.ARTICLES_KALI, new RequestItem.Builder()
            .header(sr.header())
            .body(getMultiSearchBodyBuilderFromMSB(sr.body()).from(getFrom()).size(getSize()).build())
        );
      }
    }

    return idAssociatedRequestMap;
  }

}
