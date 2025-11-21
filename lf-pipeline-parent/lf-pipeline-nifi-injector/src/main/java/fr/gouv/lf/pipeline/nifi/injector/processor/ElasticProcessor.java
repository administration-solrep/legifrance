package fr.gouv.lf.pipeline.nifi.injector.processor;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._helpers.bulk.BulkIngester;
import co.elastic.clients.elasticsearch._helpers.bulk.BulkListener;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperationBase;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.transport.BackoffPolicy;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.GsonBuilder;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.renderer.BytesRenderer;
import fr.gouv.lf.commons.impl.enums.EsClientParamsEnum;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.EsPipelineEnum;
import fr.gouv.lf.commons.impl.model.index.IndexMetadata;
import fr.gouv.lf.commons.impl.util.ElasticUtil;
import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import fr.gouv.lf.pipeline.injector.core.tools.FileTools;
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
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ElasticProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ElasticProcessor.class);

  private BulkIngester<Object> bulkIngester;

  private HashMap<String, Integer> elasticWriteClientParams;

  public static final PropertyDescriptor ROOT_DIR_TEMPO = new PropertyDescriptor.Builder()
    .name("ROOT_DIR_TEMPO").description("Répertoire pour les fichiers temporaires des versions des LEGI")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(false).build();
  public static final PropertyDescriptor SCHEME = new PropertyDescriptor.Builder()
    .name("Elasticsearch scheme").required(true).addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .build();

  public static final PropertyDescriptor HOSTS = new PropertyDescriptor.Builder()
    .name("ElasticSearch hosts")
    .description("List of ES nodes in the cluster, comma separated").required(true)
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor PORT = new PropertyDescriptor.Builder()
    .name("Elasticsearch port").required(true)
    .addValidator(StandardValidators.INTEGER_VALIDATOR).build();

  public static final PropertyDescriptor BULK_ACTIONS = new PropertyDescriptor.Builder()
    .name("Bulk actions").description("Number of actions to be inserted into one bluk request")
    .required(true).defaultValue("100").addValidator(StandardValidators.INTEGER_VALIDATOR)
    .build();

  public static final PropertyDescriptor BULK_SIZE_MB = new PropertyDescriptor.Builder()
    .name("Bulk size in MB").description("maximum size of data to be inserted into one bluk request")
    .required(true).defaultValue("100").addValidator(StandardValidators.INTEGER_VALIDATOR)
    .build();

  public static final PropertyDescriptor BULK_REQUEST_TIMEOUT = new PropertyDescriptor.Builder()
    .name("Bulk request timeout").description("maximum time to wait for a bulk request")
    .required(true).defaultValue("2m").addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .build();

  public static final PropertyDescriptor FLUSH_INTERVAL_SEC = new PropertyDescriptor.Builder()
    .name("Bulk request flush interval sec").description("time between forced flush while running bulk")
    .required(true).defaultValue("60").addValidator(StandardValidators.INTEGER_VALIDATOR)
    .build();

  public static final PropertyDescriptor CONCURENT_REQUESTS = new PropertyDescriptor.Builder()
    .name("Concurent requests")
    .description("Maximum number of bulk request to be executed simultaneously").required(true)
    .defaultValue("10").addValidator(StandardValidators.INTEGER_VALIDATOR).build();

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

  private final Cache<String, IndexMetadata> cacheMetadata = CacheBuilder.newBuilder()
    .maximumSize(50)
    .expireAfterWrite(1, TimeUnit.MINUTES)
    .build();

  @Override
  public void init(final ProcessorInitializationContext context) {
    List<PropertyDescriptor> properties = new ArrayList<>();
    properties.add(ROOT_DIR_TEMPO);
    properties.add(SCHEME);
    properties.add(HOSTS);
    properties.add(PORT);
    properties.add(BULK_ACTIONS);
    properties.add(BULK_SIZE_MB);
    properties.add(BULK_REQUEST_TIMEOUT);
    properties.add(FLUSH_INTERVAL_SEC);
    properties.add(CONCURENT_REQUESTS);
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
  public Set<Relationship> getRelationships() {
    return relationships;
  }

  @Override
  public List<PropertyDescriptor> getSupportedPropertyDescriptors() {
    return properties;
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

    FlowFile flowFile = session.get();
    if (flowFile == null) {
      return;
    }

    String indexTypeValue = flowFile.getAttribute(INDEX_TYPE_ATTRIBUTE);
    EsIndexEnum indexType = EsIndexEnum.valueOf(indexTypeValue);
    rootDirTempo = context.getProperty(ROOT_DIR_TEMPO).getValue();

    final String id = flowFile.getAttribute(ID_ATTRIBUTE);

    //On log la taille du document et la référence du document
    final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
    StringBuilder strBuilder = new StringBuilder("Index : ")
      .append(indexTypeValue)
      .append(" => ")
      .append(fileName)
      .append(" => ")
      .append(id)
      .append(" => ")
      .append("taille du document : ")
      .append(BytesRenderer.get().render(flowFile.getSize()));

    logger.info(strBuilder.toString());

    final boolean deltaMode = Boolean.parseBoolean(flowFile.getAttribute(MODE_DELTA_ATTRIBUTE));
    traceur.logMarqueurIn(this.getClass().getName() + ":" + indexTypeValue + ":" + id, flowFile);

    try {
      session.read(flowFile, in -> {
        try {
          JsonData jsonText = JsonData.from(in);
          switch (indexType) {
            case DATA_NEXT_ACCORD:
              indexBulk(context, jsonText, id, indexType, EsPipelineEnum.ATTACHMENT.getId());
              break;
            case DATA_NEXT_CIRCULAIRE:
              indexBulk(context, jsonText, id, indexType, EsPipelineEnum.ATTACHMENT.getId());
              break;
            case DATA_LIEN_SP:
            case DATA_NEXT_DEBAT:
              indexBulk(context, jsonText, id, indexType, EsPipelineEnum.ATTACHMENT.getId());
              break;
            default:
              indexBulk(context, jsonText, id, indexType);
              break;
          }

        } catch (Exception e) {
          logger.error("Erreur lors de l'indexation du fichier : executionId={} : {} - ID:{} - index:{}",
            e.hashCode(), fileName, id, indexType.getName(), e);
          deleteFailedHash(id, indexType.getName(), rootDirTempo, String.valueOf(e.hashCode()));
          throw new TechnicalException(
            "Erreur lors de l'indexation du fichier : " + fileName + " executionId="+ e.hashCode(), e);
        }
      });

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
      logger.error("Erreur lors de l'indexation", e);
      if (deltaMode) {
        session.putAttribute(flowFile, ELEMENT_STATUS_ATTRIBUTE, STATUS_KO);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, DELTA);
      } else {
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
    }
  }

  public void init(ElasticsearchClient client, int bulkActions, int bulkSizeMb, int flushIntervalSec, int concurentRequests) {
    if (bulkIngester == null) {
      initEngine(client, bulkActions, bulkSizeMb, flushIntervalSec, concurentRequests);
    }
  }

  public synchronized void initEngine(ElasticsearchClient client, int bulkActions, int bulkSizeMb,
                                      int flushIntervalSec, int concurrentRequests) {

    BulkListener<Object> bulkListener = new BulkListener<Object>() {

      @Override
      public void beforeBulk(long executionId, BulkRequest request, List<Object> contexts) {
        // NOP
        //request.timeout("2m");
      }

      @Override
      public void afterBulk(long executionId, BulkRequest request, List<Object> list, BulkResponse response) {
        // En cas de SUCCES du BULK, on identifie les éléments en erreur
        for (BulkResponseItem item : response.items()) {
          if (item.error() != null) {
            String errId = executionId + "_" + item.seqNo();
            writeMessage("error after succes bulk : executionId=" + errId + " : " + item.id() + " : " + item.error().reason());
            deleteFailedHash(item.id(), item.index(), rootDirTempo, errId);
          }
        }
      }

      private void writeMessage(String message) {
        logger.error(message);
      }

      private void writeWarningMessage(String message) {
        logger.warn(message);
      }

      @Override
      public void afterBulk(long executionId, BulkRequest request, List<Object> list, Throwable failure) {
        String idExecution = executionId + "_" + request;//. .estimatedSizeInBytes();

        try {
          String json = new GsonBuilder().create().toJson(failure);
          String errorMsg = "Error general : executionId=" + idExecution + " - " + failure.getClass().getName() + " - " + json;
          if (json != null && json.contains("GATEWAY_TIMEOUT")) {
            writeWarningMessage(errorMsg);
          } else {
            writeMessage(errorMsg);
            // En cas d'ERREUR du BULK, log des identifiants des élements qui auraient du être traités
            if (request != null) {
              String collect = request.operations()
                .stream()
                .filter(Objects::nonNull)
                .filter(op -> {
                  BulkOperationBase baseOp = (BulkOperationBase) op._get();
                  return deleteFailedHash(baseOp.id(), baseOp.index(), rootDirTempo, idExecution);
                })
                .map(r -> ((BulkOperationBase) r._get()).id())
                .collect(Collectors.joining(" / "));
              writeMessage("Ids en erreur : executionId=" + idExecution + " - " + collect);
            }
          }
        } catch (Exception e) {
          writeMessage("Error general : executionId=" + idExecution + " - " + failure.getClass().getName()
            + ", exception serialization failed with : " + e.getClass().getName()
            + " | " + e.getMessage());
          // En cas d'ERREUR du BULK, log des identifiants des élements qui auraient du être traités
          if (request != null) {
            String collect = request.operations()// requests()
              .stream()
              .filter(Objects::nonNull)
              .filter(op -> {
                BulkOperationBase baseOp = (BulkOperationBase) op._get();
                return deleteFailedHash(baseOp.id(), baseOp.index(), rootDirTempo, idExecution);
              })
              .map(r -> ((BulkOperationBase) r._get()).id())
              .collect(Collectors.joining(" / "));
            writeMessage("Ids en erreur : executionId=" + idExecution + " - " + collect);
          }
        }
      }
    };

    if (bulkIngester == null) {
      bulkIngester = BulkIngester.of(b -> b
        //.globalSettings(b -> b.operations())
        .client(client)
        .listener(bulkListener)
        .maxOperations(bulkActions)
        .maxSize(bulkSizeMb  * 1024L * 1024)
        .flushInterval(flushIntervalSec, TimeUnit.SECONDS)
        .maxConcurrentRequests(concurrentRequests)
        .backoffPolicy(BackoffPolicy.exponentialBackoff(100L, 3))
      );
    }
  }

  /**
   * Index les contenus en BULK
   *
   * @param context le context
   * @param document le document
   * @param indexType l'index
   * @param id l'id du document
   *
   * @throws IOException exception de type IOException
   */
  private void indexBulk(ProcessContext context, JsonData document, String id, EsIndexEnum indexType)
    throws IOException {
    indexBulk(context, document, id, indexType, null);
  }

  private void indexBulk(ProcessContext context, JsonData json, String id, EsIndexEnum indexType, String pipeline)
    throws IOException {

    try {
      String scheme = context.getProperty(SCHEME).getValue();
      String hosts = context.getProperty(HOSTS).getValue();
      Integer port = context.getProperty(PORT).asInteger();
      Integer bulkActions = context.getProperty(BULK_ACTIONS).asInteger();
      Integer bulkSizeMb = context.getProperty(BULK_SIZE_MB).asInteger();
      String bulkTimeout = context.getProperty(BULK_REQUEST_TIMEOUT).getValue();
      Integer flushInterval = context.getProperty(FLUSH_INTERVAL_SEC).asInteger();
      Integer concurentRequests = context.getProperty(CONCURENT_REQUESTS).asInteger();

      // récupération des paramètres depuis le fichier flow.xml
      if (Objects.isNull(elasticWriteClientParams)) {
        elasticWriteClientParams = new HashMap<>();
        elasticWriteClientParams.put(EsClientParamsEnum.MAX_CONNECT_NUM.getName(), context.getProperty(ELASTIC_MAX_CONNECT_NUM).asInteger());
        elasticWriteClientParams.put(EsClientParamsEnum.MAX_CONNECT_PER_ROUTE.getName(), context.getProperty(ELASTIC_MAX_CONNECT_PER_ROUTE).asInteger());
        elasticWriteClientParams.put(EsClientParamsEnum.CLIENT_NB_THREADS.getName(), context.getProperty(ELASTIC_CLIENT_NB_THREADS).asInteger());
        elasticWriteClientParams.put(EsClientParamsEnum.CONNECT_TIMEOUT.getName(), context.getProperty(ELASTIC_CONNECT_TIMEOUT).asInteger());
        elasticWriteClientParams.put(EsClientParamsEnum.SOCKET_TIMEOUT.getName(), context.getProperty(ELASTIC_SOCKET_TIMEOUT).asInteger());
      }

      // récupération du singleton EsWriteClient
      ElasticsearchClient esClient = ElasticUtil.getWriteClient(scheme, port, elasticWriteClientParams, hosts.split(","));

      // initilisation du bulkProcessor
      init(esClient, bulkActions, bulkSizeMb, flushInterval, concurentRequests);

      if (StringUtils.isNotBlank(id)) {
        if (json != null) {
          bulkIngester.add(op -> op
            .index(idxOp -> idxOp
                .index(indexType.getName())
                .id(id)
                .document(json)
                .pipeline(StringUtils.isNotBlank(pipeline) ? pipeline : null)
              //.timeout(Time.of(builder -> builder.time(bulkTimeout))) => N'existe plus
            )
          );
        } else {
          bulkIngester.add(op -> op
            .delete(delOp -> delOp
              .index(indexType.getName())
              .id(id)
            )
          );
        }
      } else {
        bulkIngester.add(op -> op
          .index(idxOp -> idxOp
              .index(indexType.getName())
              .id(id)
              .document(json)
              .pipeline(StringUtils.isNotBlank(pipeline) ? pipeline : null)
            //.timeout(Time.of(builder -> builder.time(bulkTimeout))) => N'existe plus
          )
        );
      }

      updateIndexMetadata(indexType, esClient);

    } catch (OutOfMemoryError e) {
      String errCode = e.hashCode() + "_" + id.hashCode();
      logger.error("Erreur OutOfMemoryError lors de l'indexation du fichier : executionId={} : ID:{} - index:{}",
        errCode, id, indexType.getName(), e);
      deleteFailedHash(id, indexType.getName(), rootDirTempo, errCode);
      throw new TechnicalException(
        "Erreur OutOfMemoryError lors de l'indexation du fichier : " + id + " executionId="+ errCode, e);
    }
  }

  /**
   * Met a jour les metadatas
   * @param esClient le client ES
   * @param indexType l'index
   *
   * @throws IOException exception de type IOException
   */
  private void updateIndexMetadata(EsIndexEnum indexType, ElasticsearchClient esClient)
    throws IOException {

    String id = indexType.getName();
    String index = EsIndexEnum.INDEXES_METADATA.getName();

    // On met à jour les metadatas si elles ne sont plus dans le cache expirant chaque minute
    // On limite les accès en GET en ne récupérant les informations que si elles ne sont pas en cache
    // On limite les accès en PUT en mettant à jour les metadatas que si elles n'ont pas été mises à jour depuis la dernière ecriture en cache.
    if(cacheMetadata.getIfPresent(id) == null) {
      // Récupère l'enregistrement dans Elasticsearch
      GetRequest getRequest = GetRequest.of(r -> r
        .index(index)
        .id(id)
      );

      GetResponse<IndexMetadata> response = esClient.get(getRequest, IndexMetadata.class);

      // Mise à jour de la donnée
      if (response.found()) {
        if (response.source() != null) {
          response.source().setLastInsertionDate(new Date());
          // Maj du cache et ajout de la requete de maj ES
          cacheMetadata.put(id, response.source());
          bulkIngester.add(op -> op
            .index(idxOp -> idxOp
              .index(index)
              .id(id)
              .document(response.source())
            )
          );
        }
      }
    }
  }

  @Override
  public void onPropertyModified(PropertyDescriptor descriptor, String oldValue, String newValue) {
    if (isBulkProcessorResetNecessary(descriptor)) {
      bulkIngester = null;
    }
  }

  private boolean isBulkProcessorResetNecessary(PropertyDescriptor descriptor) {
    return descriptor.equals(BULK_ACTIONS) || descriptor.equals(CONCURENT_REQUESTS);
  }

  /**
   * Suppression des anciens hash (texte et sommaire) qui n'ont pas été indéxés
   * @param id l'id du document
   * @param index   Pour les sous-dossiers du rootDirTempo où sont stockés les fichiers (.hash, .version)
   * @param rootDirTempo  Chemin absolu du répertoire racine (../stock_version)
   * @param idExecution l'id d'execution
   * @return true
   */
  public static boolean deleteFailedHash(String id, String index, String rootDirTempo, String idExecution){
    try{
      if(EsIndexEnum.DATA_NEXT_LEGI.getName().equals(index) || "data_legi".equals(index)){
        String filePath = rootDirTempo + "/texte" + CustomFileReader.idToHashUrl(id, "hash");
        FileTools.deleteFiles(filePath);
        logger.error("Error : executionId={} : le hash du {} de l'index {} a été supprimé car l'element n'a pas été indexé", idExecution, id, index);
      } else if ((EsIndexEnum.DATA_NEXT_SOMMAIRE.getName().equals(index) || "data_sommaire".equals(index)) && id.startsWith("LEGITEXT")){
        String filePath = rootDirTempo + "/sommaire" + CustomFileReader.idToHashUrl(id, "hash");
        FileTools.deleteFiles(filePath);
        logger.error("Error : executionId={} : le hash du {} de l'index {} a été supprimé car l'element n'a pas été indexé", idExecution, id, index);
      } else if (EsIndexEnum.DATA_LIEN_SP.getName().equals(index) || "data_lien_sp".equals(index)) {
        try {
          id=id.split("_")[1];
          String filePath = rootDirTempo + "/sp/" + id + ".xml.version";
          FileTools.deleteFiles(filePath);
          logger.error("Error : executionId={} : le hash du {} de l'index {} a été supprimé car l'element n'a pas été indexé", idExecution, id, index);
        }catch (Exception ex){ logger.error("Error : Le fichier {}.xml.version n'a pas pu être supprimé", id); }
      }
    }catch (Exception e){
      logger.error("Error : executionId={} : le hash du {} de l'index {} n'a pas pu etre supprimé", idExecution, id, index);
    }
    return true;
  }
}
