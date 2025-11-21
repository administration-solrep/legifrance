package fr.gouv.lf.engine.factory.get;


import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.response.Response;

public interface IGetFactory<T> {

  EsIndexEnum[] getIndex();

  SearchRequest.Builder build(Object... args);

  SearchRequest.Builder buildQuery(SearchRequest.Builder builder, Object... args);

  Response transform(SearchResponse<T> esResponse, Object... args);
}
