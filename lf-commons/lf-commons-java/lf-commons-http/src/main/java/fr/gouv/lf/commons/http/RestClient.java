package fr.gouv.lf.commons.http;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.function.Function;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Feature;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.http.HttpStatus;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.logging.LoggingFeature;
import org.glassfish.jersey.logging.LoggingFeature.Verbosity;
import org.glassfish.jersey.message.internal.MessageBodyProviderNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Strings;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.PairList;
import fr.gouv.lf.commons.core.exceptions.AbstractLegiException;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.exceptions.EngineUnavailableException;
import fr.gouv.lf.commons.core.exceptions.ErrorResponse;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.exceptions.ValidationException;
import fr.gouv.lf.commons.core.exceptions.WrongAuthenticationException;

/*
 * this class represents a generic REST client
 * it acts as a wrapper to Jersey client
 *
 */
public class RestClient {

  private static final Logger LOGGER = LoggerFactory.getLogger(RestClient.class);

  private static final java.util.logging.Logger UTIL_LOGGER = java.util.logging.Logger
        .getLogger(RestClient.class.getName());

  private static final String METHOD_GET = "GET";
  private static final String METHOD_POST = "POST";
  private static final String METHOD_PUT = "PUT";
  private static final String METHOD_DELETE = "DELETE";
  private static final String METHOD_OPTIONS = "OPTIONS";

  URI applicationUri;
  WebTarget applicationWebTarget;
  Function<String, TechnicalException> technicalExceptionSupplier = EngineUnavailableException::new;

  /**
   * Constructor using an URI to the application
   *
   * @param applicationUri
   */
  public RestClient(URI applicationUri) {
      this(applicationUri, null, null);
  }

  /**
   * Constructor using an URI to the application
   * Includes the credentials to be used for basic auth for the proxied app, no auth if username or password in null
   */
  public RestClient(URI applicationUri, String basicAuthenticationUsername, String basicAuthenticationPassword) {
      super();
      this.applicationUri = applicationUri;

      Feature feature = new LoggingFeature(UTIL_LOGGER, java.util.logging.Level.FINE,
            Verbosity.PAYLOAD_ANY, null);

      ClientBuilder builder = ClientBuilder.newBuilder().register(feature);

      if(basicAuthenticationPassword!=null && basicAuthenticationUsername!=null) {
        HttpAuthenticationFeature authenticationFeature =
            HttpAuthenticationFeature.basic(basicAuthenticationUsername, basicAuthenticationPassword);
        builder.register(authenticationFeature);
      }

      this.applicationWebTarget = builder.build().target(this.applicationUri);
  }

  /**
   * @param exceptionSupplier fournit l'exception soulevée en cas d'erreur de l'appel HTTP a partir d'un message
   */
  public void setExceptionRaised(Function<String, TechnicalException> exceptionSupplier) {
    if(exceptionSupplier==null) return;
    this.technicalExceptionSupplier = exceptionSupplier;
  }

  /**
   * constructor using a string uri to the application
   *
   * @param serviceUrl
   * @throws MalformedURLException
   */
  public RestClient(String serviceUrl) {
      this(URI.create(serviceUrl));
  }

  public <T> T options(String path, PairList<String, String> requestParamEntries,
                       MediaType responseMediaType, Class<T> responseClazz) {
      return this.request(METHOD_OPTIONS, path, requestParamEntries, responseMediaType,
            responseClazz);
  }

  public <T> T get(String path, PairList<String, String> requestParamEntries,
        MediaType responseMediaType, Class<T> responseClazz) {
      return this.request(METHOD_GET, path, requestParamEntries, responseMediaType, responseClazz);
  }

  public <T> T delete(String path, PairList<String, String> requestParamEntries,
        MediaType responseMediaType, Class<T> responseClazz) {
      return this.request(METHOD_DELETE, path, requestParamEntries, responseMediaType,
            responseClazz);
  }

  public <R, T> T post(String path, MediaType requestMediaType, R request,
        MediaType responseMediaType, Class<T> responseClazz) {
      return this.request(METHOD_POST, path, null, requestMediaType, request, responseMediaType,
            responseClazz);
  }

  public <R, T> T put(String path, MediaType requestMediaType, R request,
        MediaType responseMediaType, Class<T> responseClazz) {
      return this.request(METHOD_PUT, path, null, requestMediaType, request, responseMediaType,
            responseClazz);
  }

  private <T> T request(String method, String path, PairList<String, String> requestParamEntries,
        MediaType responseMediaType, Class<T> responseClazz) {
      return this.request(method, path, requestParamEntries, null, null, responseMediaType,
            responseClazz);
  }

  /**
   * Actually handle an HTTP request
   *
   * @param method
   *           : name of the method
   * @param path
   *           : path to the service
   * @param requestParamEntries
   *           : additional request params
   * @param requestMediaType
   *           : mime type of the request object if any
   * @param request
   *           : body of the request
   * @param responseMediaType
   *           : mime type of the expected response
   * @param responseClazz
   *           : expected response
   * @return
   */
  private <R, T> T request(String method, String path,
        PairList<String, String> requestParamEntries, MediaType requestMediaType, R request,
        MediaType responseMediaType, Class<T> responseClazz) {

      final Response response = createResponse(method, path, requestParamEntries, requestMediaType,
            request, responseMediaType, new GenericType<>(responseClazz));

      // --- check
      LOGGER.debug("status={}", response.getStatus());
      LOGGER.debug("full status={}", response.getStatusInfo());
      LOGGER.debug("mediaType={}", response.getMediaType());

      // perform normal deserialization if status OK; else, delegate
      // response unwrapping to mapErrorToException(...)
      if (response.getStatus() == Response.Status.OK.getStatusCode()) {
        // --- handle response
        return response.readEntity(responseClazz);
      } else {
        throw mapErrorToException(response);
      }
  }

  /**
   * Default implementation that unwraps raw content to create an exception. If you want to
   * implement a custom behavior, override this method to provide a custom unwrapping of response
   * to build a custom exception.
   *
   * @param response
   * @return
   */
  protected AbstractLegiException mapErrorToException(final Response response) {

      ErrorResponse error = null;

      try {
        error = response.readEntity(ErrorResponse.class);
      }catch (final MessageBodyProviderNotFoundException e) {
        //Dans le cas ou on ne peut pas mapper l'erreur en retour c'est que nous avons une erreur autre (LB par exemple)
        //On renvoie donc que le service n'est pas dispo
        return new EngineUnavailableException(e.getMessage(),e);
      }catch (final Exception e) {

        return new BusinessException(e.getMessage(), e);
      }

      LOGGER.debug("ErrorResponse => className: {}, status : {}, message: {}",
            error.getExceptionDetails() != null ? error.getExceptionDetails().getExceptionName() : "Erreur sans détails", error.getStatus(), error.getMessage());

      if (HttpStatus.SC_UNAUTHORIZED == response.getStatus()) {
        return new WrongAuthenticationException(error.getMessage());
      }

      if (HttpStatus.SC_BAD_REQUEST == response.getStatus()) {
        return new ValidationException(error.getMessage(), error.getErrorCode());
      }

      if (HttpStatus.SC_SERVICE_UNAVAILABLE == response.getStatus()) {
        return new TechnicalException(error.getMessage());
      }
      return new BusinessException(error.getMessage());
  }

  /**
   *
   * @param path
   * @param requestParamEntries
   * @param responseMediaType
   * @return
   */
  private Invocation.Builder prepareInvocationBuilder(String path,
                                                      PairList<String, String> requestParamEntries, MediaType responseMediaType) {

      // -- build
      WebTarget methodWebTarget = this.applicationWebTarget.path(path);

      // --- add any requestParams
      if (requestParamEntries != null) {
        for (final Pair<String, String> entry : requestParamEntries.getList()) {
            if (Strings.isNullOrEmpty(entry.getValue())) {
              continue;
            }
            methodWebTarget = methodWebTarget.queryParam(entry.getKey(), entry.getValue());
        }
      }

      final Invocation.Builder invocationBuilder = methodWebTarget.request();
      handleRequest(path, invocationBuilder);
      invocationBuilder.accept(responseMediaType);

      return invocationBuilder;

  }

  /**
   * Allow child class to participate to the Invocation.Builder phase. This is a no-op
   * implementation
   */
  protected void handleRequest(final String path, final Invocation.Builder invocationBuilder) {
      // NOSONAR
      // No-op, please override
  }

  /**
   *
   * @param path
   * @return
   */
  public String getForString(String path) {

      WebTarget methodWebTarget = this.applicationWebTarget.path(path);
      Invocation.Builder invocationBuilder = methodWebTarget.request();

      return invocationBuilder.get(String.class);
  }

  /**
   * Create response
   *
   * @param method
   * @param path
   * @param requestParamEntries
   * @param requestMediaType
   * @param request
   * @param responseMediaType
   * @param genericType
   * @return
   */
  protected <R, T> Response createResponse(final String method, final String path,
        final PairList<String, String> requestParamEntries, final MediaType requestMediaType,
        final R request, final MediaType responseMediaType, final GenericType<T> genericType) {

      // --- prepare invocation
      final Invocation.Builder invocationBuilder = this.prepareInvocationBuilder(path,
            requestParamEntries, responseMediaType);

      // --- create request
      if (request == null) {
        return invocationBuilder.method(method);
      }

      final Entity<R> entity = Entity.entity(request, requestMediaType);

      try {
        return invocationBuilder.method(method, entity);
      } catch (ProcessingException pe) {
        throw technicalExceptionSupplier.apply(pe.getMessage());
      }
  }

}
