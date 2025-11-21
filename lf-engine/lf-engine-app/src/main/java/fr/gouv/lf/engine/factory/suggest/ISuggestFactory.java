package fr.gouv.lf.engine.factory.suggest;

import co.elastic.clients.elasticsearch.core.SearchRequest;

import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;

/**
 *
 * @author user
 *
 * @param <S>
 *           searchRequest : request de l'api
 * @param <R>
 *           searchResult : enregistrement formatté
 * @param <T>
 *           searchResponse : retour de l'api
 */
public interface ISuggestFactory<S extends SuggestRequest> {

  public SearchRequest.Builder build(S request);

  public void buildFields(SearchRequest.Builder sourceBuilder);

  public void buildQuery(SearchRequest.Builder sourceBuilder, S request);

  public void buildAggregation(SearchRequest.Builder sourceBuilder);

  public EsIndexEnum[] getIndex();

  public String[] getStoredFields();

  public String[] getDocValueFields();

  public String[] getDocSourceFields();

  public String[] getOrigins();

  public String[] getNatures();

  public String[] getHighlightFields();

}
