package fr.gouv.lf.commons.http;

import java.net.URI;
import java.util.function.Function;

import com.google.common.base.Strings;

import fr.gouv.lf.commons.core.PairList;
import fr.gouv.lf.commons.core.exceptions.EngineUnavailableException;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import jakarta.ws.rs.core.MediaType;

/**
 * This is a generic HttpProxy. the purpose of this class is to transform java calls into HTTP
 * messages
 *
 * @author fbarmes
 *
 */
public abstract class AbstractRestProxy {

  private static final String PATH_SEPARATOR = "/";

  private static final String METHOD_NAME_PING = "ping";

  URI applicationUri;
  String serviceName;

  RestClient restClient;

  /**
   * Basic constructor for a REST proxy
   *
   * @param applicationUriAsString
   *           : an uri to the application (http://<host>:<port>/context)
   * @param serviceName
   *           : path to the service from the application root context
   */
  public AbstractRestProxy(String applicationUriAsString, String serviceName) {
      this(URI.create(applicationUriAsString), serviceName);
  }

  public AbstractRestProxy(String applicationUriAsString, String serviceName, String basicAuthUsername, String basicAuthPassword) {
    this(URI.create(applicationUriAsString), serviceName, basicAuthUsername, basicAuthPassword);
  }

  /**
   * URI constructor.
   *
   * @param applicationURi
   * @param serviceName
   */
  public AbstractRestProxy(URI applicationURi, String serviceName) {
      this(applicationURi, serviceName, null, null);
  }

  private AbstractRestProxy(URI applicationURi, String serviceName, String basicAuthUsername, String basicAuthPassword) {
      super();
      this.applicationUri = applicationURi;
      this.serviceName = serviceName;
      if(basicAuthUsername!=null && basicAuthPassword!=null) {
        this.restClient = new RestClient(applicationURi, basicAuthUsername, basicAuthPassword);
      } else {
        this.restClient = new RestClient(applicationURi);
      }
      this.restClient.setExceptionRaised(getExceptionRaised());
  }

  protected Function<String, TechnicalException> getExceptionRaised() {
    return EngineUnavailableException::new; // proxy vers engine par défaut si non précisé
  }

  /**
   * Basic HTTP GET for a given mediaType
   *
   * @param path
   * @param mediaType
   * @param responseClazz
   * @return
   */
  public <T> T doGet(String path, MediaType mediaType, Class<T> responseClazz) {
      return this.doGet(path, new String[] {}, mediaType, responseClazz);
  }

  /**
   * More advanced HTTP GET with variable additionnal Path parameters and requestParams
   *
   * @param path
   * @param morePathParams
   * @param mediaType
   * @param responseClazz
   * @return
   */
  public <T> T doGet(String path, String[] morePathParams, MediaType mediaType,
        Class<T> responseClazz) {
      return this.restClient.get(this.fullPath(path, morePathParams), null, mediaType,
            responseClazz);
  }

  public <T> T doGet(String path, String[] morePathParams, PairList<String, String> requestParams,
        MediaType responseMediaType, Class<T> responseClazz) {
      return this.restClient.get(this.fullPath(path, morePathParams), requestParams,
            responseMediaType, responseClazz);
  }

  /**
   * Complete method for post calls
   *
   * @param path
   *           the path to the method
   * @param requestMediaType
   *           content type of the request
   * @param request
   *           request as an object
   * @param responseMediaType
   *           expected response media type
   * @param responseClazz
   *           expected response class
   * @return
   */
  public <R, T> T doPost(String path, String[] morePathParams, MediaType requestMediaType,
        R request, MediaType responseMediaType, Class<T> responseClazz) {
      return this.restClient.post(this.fullPath(path, morePathParams), requestMediaType, request,
            responseMediaType, responseClazz);

  }

  /**
   * Compute a full path given multiple path elements
   *
   * @param path
   * @param morePathParams
   * @return
   */
  protected String fullPath(String path, String[] morePathParams) {

      // --- check input values
      if (morePathParams == null) {
        morePathParams = new String[] {};
      }

      // --- initialize build
      StringBuilder sb = new StringBuilder(this.serviceName);

      // --- add main path if exists
      if (!Strings.isNullOrEmpty(path)) {
        sb.append(PATH_SEPARATOR).append(path);
      }

      // --- add any non empty additional elements
      for (String pathParam : morePathParams) {

        if (Strings.isNullOrEmpty(pathParam)) {
            continue;
        }
        sb.append(PATH_SEPARATOR).append(pathParam);
      }

      return sb.toString();
  }

  public String ping() {
      return this.doGet(METHOD_NAME_PING, MediaType.TEXT_PLAIN_TYPE, String.class);
  }

}
