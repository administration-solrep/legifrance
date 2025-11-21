package fr.gouv.lf.pipeline.nifi.injector.processor;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.DeleteByQueryRequest;
import co.elastic.clients.elasticsearch.core.DeleteByQueryResponse;
import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.GetResponse;
import fr.gouv.lf.commons.impl.enums.EsClientParamsEnum;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.index.IndexMetadata;
import fr.gouv.lf.commons.impl.util.ElasticUtil;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ ElasticUtil.class, ElasticsearchClient.class, GetResponse.class })
public class DeleteElasticDataProcessorTest {

  private static final String ELASTIC_QUERY = "{\"query\":{\"ids\":{\"values\":[\"TEST\"]}}}";
  private static final int ELASTIC_PORT = 9200;
  private static final String ELASTIC_SCHEME = "http";
  private static final String ELASTIC_HOST = "elasticsearch.local";

  @Mock
  private ElasticsearchClient elasticsearchClient;
  @Mock
  private DeleteByQueryResponse response;
  @Mock
  private GetResponse<IndexMetadata> getResponse;

  @Before
  // On mock les intéractions avec Elasticsearch
  public void init() throws IOException {

    final HashMap<String, Integer> elasticWriteClientParams = new HashMap<String, Integer>();
    elasticWriteClientParams.put(EsClientParamsEnum.MAX_CONNECT_NUM.getName(), 100);
    elasticWriteClientParams.put(EsClientParamsEnum.MAX_CONNECT_PER_ROUTE.getName(), 100);
    elasticWriteClientParams.put(EsClientParamsEnum.CLIENT_NB_THREADS.getName(), 100);
    elasticWriteClientParams.put(EsClientParamsEnum.CONNECT_TIMEOUT.getName(), 5000);
    elasticWriteClientParams.put(EsClientParamsEnum.SOCKET_TIMEOUT.getName(), 151000);

    PowerMockito.mockStatic(ElasticUtil.class);
    PowerMockito
      .when(ElasticUtil.getWriteClient(ELASTIC_SCHEME, ELASTIC_PORT, elasticWriteClientParams, ELASTIC_HOST))
      .thenReturn(elasticsearchClient);
    Mockito.when(elasticsearchClient.deleteByQuery(Mockito.any(DeleteByQueryRequest.class))).thenReturn(response);
    Mockito.when(elasticsearchClient.get(Mockito.any(GetRequest.class), Mockito.eq(IndexMetadata.class))).thenReturn(getResponse);
    Mockito.when(getResponse.found()).thenReturn(false);
  }

  @Test
  public void should_execute_delete_query_with_query_in_attribute() throws IOException {
    Map<String, String> attributes = new HashMap<>();
    attributes.put(AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE, EsIndexEnum.DATA_NEXT_LEGI.toString());
    attributes.put(AbstractSimpleProcessor.FILE_NAME_ATTRIBUTE, "LEGITEXT000000000000.xml");
    attributes.put(AbstractSimpleProcessor.ELASTIC_QUERY, ELASTIC_QUERY);
    TestRunner runner = runWithFlowContentAndAttribute("", attributes);
    runner.assertAllFlowFilesTransferred(DeleteElasticDataProcessor.SUCCESS, 1);
    Mockito.verify(elasticsearchClient).deleteByQuery(Mockito.any(DeleteByQueryRequest.class));
  }

  @Test
  public void should_execute_delete_query_with_default_query() throws IOException {
    Map<String, String> attributes = new HashMap<>();
    attributes.put(AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE, EsIndexEnum.DATA_NEXT_LEGI.toString());
    attributes.put(AbstractSimpleProcessor.FILE_NAME_ATTRIBUTE, "LEGITEXT000000000000.xml");
    TestRunner runner = runWithFlowContentAndAttribute("", attributes);
    runner.assertAllFlowFilesTransferred(DeleteElasticDataProcessor.SUCCESS, 1);
    Mockito.verify(elasticsearchClient).deleteByQuery(Mockito.any(DeleteByQueryRequest.class));
  }

  private TestRunner runWithFlowContentAndAttribute(String flowContent, Map<String, String> attributes) {
    TestRunner runner = TestRunners.newTestRunner(DeleteElasticDataProcessor.class);
    runner.setProperty(DeleteElasticDataProcessor.SCHEME, ELASTIC_SCHEME);
    runner.setProperty(DeleteElasticDataProcessor.HOSTS, ELASTIC_HOST);
    runner.setProperty(DeleteElasticDataProcessor.PORT, String.valueOf(ELASTIC_PORT));
    runner.setProperty(DeleteElasticDataProcessor.ELASTIC_MAX_CONNECT_NUM, String.valueOf(100));
    runner.setProperty(DeleteElasticDataProcessor.ELASTIC_MAX_CONNECT_PER_ROUTE, String.valueOf(100));
    runner.setProperty(DeleteElasticDataProcessor.ELASTIC_CLIENT_NB_THREADS, String.valueOf(100));
    runner.setProperty(DeleteElasticDataProcessor.ELASTIC_CONNECT_TIMEOUT, String.valueOf(5000));
    runner.setProperty(DeleteElasticDataProcessor.ELASTIC_SOCKET_TIMEOUT, String.valueOf(151000));
    runner.enqueue(flowContent, attributes);
    runner.run();
    return runner;
  }

}
