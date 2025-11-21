package fr.gouv.lf.engine.api.file.proxy;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Arrays;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import fr.gouv.lf.commons.core.PairList;
import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.engine.api.controller.FileController;

public class FileProxy extends AbstractRestProxy implements FileController {
  public static final String SERVICE_NAME = "file";
  public static final String METHOD_NAME_JO = "jo";
  public static final String METHOD_NAME_ALL = "all";
  public static final String METHOD_NAME_CHECK_VALIDITY = "checkFileValidity";
  public static final String METHOD_NAME_GET_FILE_METADATA = "getFileMetadata";

  private static Logger logger = LoggerFactory.getLogger(FileProxy.class);

  private String applicationUri;

  public FileProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
      applicationUri = applicationURi.toString() + "/" + SERVICE_NAME + "/";
  }

  public FileProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
      applicationUri = applicationUriAsString + "/" + SERVICE_NAME + "/";
  }

  @Override
  public ResponseEntity<StreamingResponseBody> getJo(String type, String id) {
      HttpHeaders headers = new HttpHeaders();
      headers.setAccept(Arrays.asList(MediaType.ALL));

      //TODO À mettre dans une classe de configuration
      // instanciation d'un webClient en iniitialisant le maxInmEMORYSize à -1 qui signifie unlimited
      WebClient webClient = WebClient.builder()
    .codecs(conf ->{
      conf.defaultCodecs().maxInMemorySize(-1);
    }).build();

      //instantiation du responseEntity
    ResponseEntity<Resource> responseEntity=null;
    StreamingResponseBody streamResponse= null;
    try {
      //on GET le stream via engine qui charge les documents depuis  le file system
      responseEntity = webClient.get().uri(applicationUri + METHOD_NAME_ALL + "/" + type + "/" + id)
          .accept(MediaType.ALL).retrieve().toEntity(Resource.class).block();
      InputStream inputStream = responseEntity.getBody().getInputStream();
      streamResponse = outputStream -> {
        IOUtils.copy(inputStream, outputStream);
      };

    } catch (IOException e) {
      logger.error("Erreur lors de la récupération du fichier id : {} , type : {}",id,type);
      return  ResponseEntity.status(responseEntity.getStatusCode()).headers(headers).body(streamResponse);
    }

    return  ResponseEntity.status(responseEntity.getStatusCode()).headers(headers).body(streamResponse);

  }

  @Override
  public String checkFileValidity(String id) {
      PairList<String, String> requestParams = new PairList<>();
      requestParams.addPair("fileId", id);
      return doGet(METHOD_NAME_CHECK_VALIDITY, new String[0], requestParams,
            jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE, String.class);
  }

  @Override
  public ResponseEntity<StreamingResponseBody> getFile(String type, String id) {
    HttpHeaders headers = new HttpHeaders();
    headers.setAccept(Arrays.asList(MediaType.ALL));

  //TODO À mettre dans une classe de configuration
      // instanciation d'un webClient en iniitialisant le maxInmEMORYSize à -1 qui signifie unlimited
      WebClient webClient = WebClient.builder()
    .codecs(conf ->{
      conf.defaultCodecs().maxInMemorySize(-1);
    }).build();

      //instantiation du responseEntity
    ResponseEntity<Resource> responseEntity=null;
    StreamingResponseBody streamResponse= null;
    try {
      //on GET le stream via engine qui charge les documents depuis  le file system
      responseEntity = webClient.get().uri(applicationUri + METHOD_NAME_ALL + "/" + type + "/" + id)
          .accept(MediaType.ALL).retrieve().toEntity(Resource.class).block();
      InputStream inputStream = responseEntity.getBody().getInputStream();
      streamResponse = outputStream -> {
        IOUtils.copy(inputStream, outputStream);
      };

    } catch (IOException e) {
      logger.error("Erreur lors de la récupération du fichier id : {} , type : {}",id,type);
      return  ResponseEntity.status(responseEntity.getStatusCode()).headers(headers).body(streamResponse);
    }

    return  ResponseEntity.status(responseEntity.getStatusCode()).headers(headers).body(streamResponse);


  }

  @Override
  public FileMetadata getFileMetadata(String id) {
      PairList<String, String> requestParams = new PairList<>();
      requestParams.addPair("fileId", id);
      return doGet(METHOD_NAME_GET_FILE_METADATA, new String[0], requestParams,
            jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE, FileMetadata.class);
  }

}
