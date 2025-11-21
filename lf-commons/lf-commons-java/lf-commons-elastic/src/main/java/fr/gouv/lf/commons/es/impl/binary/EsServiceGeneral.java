package fr.gouv.lf.commons.es.impl.binary;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.es.IServiceGeneral;
import fr.gouv.lf.commons.es.config.IClusterKey;
import fr.gouv.lf.commons.es.config.IIndex;
import fr.gouv.lf.commons.es.context.DefaultEsContext;
import fr.gouv.lf.commons.es.context.EsContext;
import org.elasticsearch.client.RestClient;

/**
 * Services de gestion générique dans ElasticSearch (search).
 *
 * @author gsimonet
 */
public class EsServiceGeneral<U> extends EsService<U> implements IServiceGeneral<U> {

  /** Contexte ElasticSearch. */
  private final EsContext context;

  /** Cluster géré par le service. */
  private final IClusterKey clusterKey;

  /**
   * Initialise un nouveau service générique ElasticSearch avec le contexte ElasticSearch et le
   * cluster par défaut.
   */
  public EsServiceGeneral() {
    this(DefaultEsContext.instance(), null);
  }

  /**
   * Initialise un nouveau service générique ElasticSearch.
   *
   * @param clusterKey
   *           Cluster à gérer (ou <code>null</code> en l'absence de cluster)
   */
  public EsServiceGeneral(EsContext context, IClusterKey clusterKey) {
    super();

    EngineValidate.notNull(context, ValidationProperties.ES_CONTEXT_NULL);

    this.context = context;
    this.clusterKey = clusterKey;
  }

  @Override
  public ElasticsearchClient getReadClient() {
    return context.getReadClient(clusterKey);
  }

  @Override
  public ElasticsearchClient getWriteClient() {
    return context.getWriteClient(clusterKey);
  }

  @Override
  public RestClient getLowLevelClient() {
    return context.getReadLowLevelClient(clusterKey);
  }

  @Override
  public IndexResponse index(IIndex index, U obj) {
    return super.index(index.getName(), obj);
  }

  @Override
  public IndexResponse index(IIndex index, U obj, String id) {
    return super.index(index.getName(), obj, id);
  }

  @Override
  public long count(IIndex indexType, Query query) {
    IIndex[] index = new IIndex[] { indexType };

    return count(index, query);
  }

  @Override
  public long count(IIndex[] index, Query query) {
    String[] indexes = new String[index.length];

    for (int i = 0; i < index.length; i++) {
      indexes[i] = index[i].getName();
    }

    CountResponse response = super.count(indexes, query);

    long nbDoc = response.count();

    return nbDoc;
  }

  @Override
  public GetResponse<U> executeGet(GetRequest getRequest, Class<U> clazz) {
    return super.executeGet(getRequest, clazz);
  }

  @Override
  public SearchResponse<U> executeSearch(SearchRequest searchRequest, Class<U> clazz) {
    return super.executeSearch(searchRequest, clazz);
  }

  @Override
  public ScrollResponse<U> executeScroll(ResponseBody<U> scrollResp, Class<U> clazz) {
    return super.executeScroll(scrollResp, clazz);
  }
}
