package fr.gouv.lf.pipeline.nifi.injector.processor;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.enums.EsClientParamsEnum;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.index.IndexMetadata;
import fr.gouv.lf.commons.impl.util.ElasticUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.StringReader;
import java.util.*;

public class DeleteElasticDataProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DeleteElasticDataProcessor.class);

  private Map<String, Integer> elasticWriteClientParams;

  public static final PropertyDescriptor SCHEME = new PropertyDescriptor.Builder()
    .name("Elasticsearch scheme").required(true)
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor HOSTS = new PropertyDescriptor.Builder()
    .name("ElasticSearch hosts")
    .description("List of ES nodes in the cluster, comma separated").required(true)
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor PORT = new PropertyDescriptor.Builder()
    .name("Elasticsearch port").required(true)
    .addValidator(StandardValidators.INTEGER_VALIDATOR).build();

  public static final PropertyDescriptor ELASTIC_MAX_CONNECT_NUM = new PropertyDescriptor.Builder()
    .name("Elastic Max Connect Num").description("maximum total connection elasticsearch")
    .addValidator(StandardValidators.INTEGER_VALIDATOR).build();

  public static final PropertyDescriptor ELASTIC_MAX_CONNECT_PER_ROUTE = new PropertyDescriptor.Builder()
    .name("Elastic Max Connect Per Route").description("maximum connection per route elasticsearch")
    .addValidator(StandardValidators.INTEGER_VALIDATOR).build();

  public static final PropertyDescriptor ELASTIC_CLIENT_NB_THREADS = new PropertyDescriptor.Builder()
    .name("Elastic Client Nb Threads").description("number threads elasticsearch")
    .addValidator(StandardValidators.INTEGER_VALIDATOR).build();

  public static final PropertyDescriptor ELASTIC_CONNECT_TIMEOUT = new PropertyDescriptor.Builder()
    .name("Elastic Connect Timeout").description("connect timeout elasticsearch")
    .addValidator(StandardValidators.INTEGER_VALIDATOR).build();

  public static final PropertyDescriptor ELASTIC_SOCKET_TIMEOUT = new PropertyDescriptor.Builder()
    .name("Elastic Socket Timeout").description("socket timeout elasticsearch")
    .addValidator(StandardValidators.INTEGER_VALIDATOR).build();

  public static final Relationship DELTA = new Relationship.Builder().name("DELTA")
    .description("Relationship for delta mode").build();

  @Override
  public void init(final ProcessorInitializationContext context) {
    super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.add(SCHEME);
      properties.add(HOSTS);
      properties.add(PORT);
      properties.add(ELASTIC_MAX_CONNECT_NUM);
      properties.add(ELASTIC_MAX_CONNECT_PER_ROUTE);
      properties.add(ELASTIC_CLIENT_NB_THREADS);
      properties.add(ELASTIC_CONNECT_TIMEOUT);
      properties.add(ELASTIC_SOCKET_TIMEOUT);
      this.properties = Collections.unmodifiableList(properties);

      Set<Relationship> relationships = new HashSet<>();
      relationships.add(SUCCESS);
      relationships.add(ERROR);
      relationships.add(DELTA);
      this.relationships = Collections.unmodifiableSet(relationships);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

    FlowFile flowFile = session.get();
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);
    if (flowFile == null) {
      return;
    }
    String indexTypeValue = flowFile.getAttribute(INDEX_TYPE_ATTRIBUTE);
    EsIndexEnum indexType = EsIndexEnum.valueOf(indexTypeValue);

    final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
    final String query = flowFile.getAttribute(ELASTIC_QUERY);
    final boolean deltaMode = Boolean.parseBoolean(flowFile.getAttribute(MODE_DELTA_ATTRIBUTE));

    try {
      session.read(flowFile, in -> delete(context, query, indexType));

      logger.info("{} - {}", indexType, fileName);

      if (deltaMode) {
        session.putAttribute(flowFile, ELEMENT_STATUS_ATTRIBUTE, STATUS_OK);
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        session.transfer(flowFile, DELTA);
      } else {
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        session.transfer(flowFile, SUCCESS);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la suppressions des données de l'index {} via la query : {}", indexType.getName(), query, e);
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    }
  }

  /**
   * Index les contenus en BULK
   *
   * @param context le context
   * @param query la requête
   * @param indexType l'index
   *
   * @throws IOException l'exception
   */
  private void delete(ProcessContext context, String query, EsIndexEnum indexType)
    throws IOException {

    String scheme = context.getProperty(SCHEME).getValue();
    String hosts = context.getProperty(HOSTS).getValue();
    Integer port = context.getProperty(PORT).asInteger();

    // récupération des paramètres depuis le fichier flow.xml
    if(Objects.isNull(elasticWriteClientParams)) {
      elasticWriteClientParams = new HashMap<>();
      elasticWriteClientParams.put(EsClientParamsEnum.MAX_CONNECT_NUM.getName(), context.getProperty(ELASTIC_MAX_CONNECT_NUM).asInteger());
      elasticWriteClientParams.put(EsClientParamsEnum.MAX_CONNECT_PER_ROUTE.getName(), context.getProperty(ELASTIC_MAX_CONNECT_PER_ROUTE).asInteger());
      elasticWriteClientParams.put(EsClientParamsEnum.CLIENT_NB_THREADS.getName(), context.getProperty(ELASTIC_CLIENT_NB_THREADS).asInteger());
      elasticWriteClientParams.put(EsClientParamsEnum.CONNECT_TIMEOUT.getName(), context.getProperty(ELASTIC_CONNECT_TIMEOUT).asInteger());
      elasticWriteClientParams.put(EsClientParamsEnum.SOCKET_TIMEOUT.getName(), context.getProperty(ELASTIC_SOCKET_TIMEOUT).asInteger());
    }

    ElasticsearchClient esClient = ElasticUtil.getWriteClient(scheme, port, elasticWriteClientParams, hosts);

    Query queryy;

    if (StringUtils.isNotBlank(query)) {
      queryy = Query.of(builder -> builder.withJson(new StringReader(query)));
    } else {
      queryy = new MatchAllQuery.Builder().build()._toQuery();
    }

    DeleteByQueryRequest request = DeleteByQueryRequest.of(builder -> builder
      .index(indexType.getName())
      .query(queryy)
      .refresh(true)
    );

    try {
      esClient.deleteByQuery(request);
    } catch (IOException | ElasticsearchException ex) {
      logger.error("Erreur lors de la suppressions des données de l'index {} via la query : {}", indexType, request, ex);
      throw new TechnicalException("La suppression n'a pas pu se faire cause : " + ex.getMessage());
    }
    updateIndexMetadata(indexType, esClient);
  }

  private void updateIndexMetadata(EsIndexEnum indexType, ElasticsearchClient esClient) throws IOException {

    String id = indexType.getName();
    String index = EsIndexEnum.INDEXES_METADATA.getName();

    // Récupère l'enregistrement
    GetRequest getRequest = GetRequest.of(r -> r
      .index(index)
      .id(id)
    );
    GetResponse<IndexMetadata> response = esClient.get(getRequest, IndexMetadata.class);

    // Mise à jour
    if (response.found()) {
      if (response.source() != null) {
        response.source().setLastInsertionDate(new Date());
        IndexRequest<IndexMetadata> indexRequest = IndexRequest.of(ir -> ir
          .index(index)
          .id(id)
          .document(response.source())
        );
        esClient.index(indexRequest);
      }
    }
  }

}
