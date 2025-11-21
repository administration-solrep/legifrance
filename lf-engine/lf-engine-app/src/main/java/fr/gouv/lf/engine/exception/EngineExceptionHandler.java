package fr.gouv.lf.engine.exception;

import java.sql.Timestamp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import fr.gouv.lf.commons.core.exceptions.ErrorResponse;
import fr.gouv.lf.commons.core.exceptions.ExceptionDetails;
import fr.gouv.lf.commons.core.exceptions.ValidationException;
import fr.gouv.lf.commons.core.exceptions.WrongAuthenticationException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class EngineExceptionHandler {
  private static final Logger logger = LoggerFactory.getLogger(EngineExceptionHandler.class);

  private static final String UNAUTHORIZED_MESSAGE_ERROR = "Accès non autorisé";
  private static final String ELASTICSEARCH_MESSAGE_ERROR = "Une erreur est survenue dans le moteur de recherche";
  private static final String VALIDATION_MESSAGE_ERROR = "Exception levée {} à cause d'un champ non valide";
  private static final String JSON_PARSING_MESSAGE_ERROR = "Le format de la requête est invalide. Veuillez vérifier le formatage de votre requête";

  private static final String DEFAULT_MESSAGE_ERROR = "Une exception non gérée est survenue, veuillez contacter l'administrateur";

  @ExceptionHandler(WrongAuthenticationException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorizedException(
        WrongAuthenticationException e) {
      logger.error(UNAUTHORIZED_MESSAGE_ERROR, e);
      return new ResponseEntity<>(createErrorResponse(HttpStatus.UNAUTHORIZED, e),
            HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(ValidationException e) {
      logger.warn(VALIDATION_MESSAGE_ERROR, e.getMessage());
      return new ResponseEntity<>(createErrorResponse(HttpStatus.BAD_REQUEST, e),
            HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(ElasticsearchException.class)
  public ResponseEntity<ErrorResponse> handleSearchException(ElasticsearchException e) {
      logger.error(ELASTICSEARCH_MESSAGE_ERROR, e);
      return new ResponseEntity<>(
            createErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, e, ELASTICSEARCH_MESSAGE_ERROR),
            HttpStatus.SERVICE_UNAVAILABLE);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleJSONParsingError(Exception e) {
      logger.error(JSON_PARSING_MESSAGE_ERROR, e);
      return new ResponseEntity<>(
            createErrorResponse(HttpStatus.BAD_REQUEST, e, JSON_PARSING_MESSAGE_ERROR),
            HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleAll(Exception e) {
      logger.error(DEFAULT_MESSAGE_ERROR, e);
      return new ResponseEntity<>(
            createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e, DEFAULT_MESSAGE_ERROR),
            HttpStatus.INTERNAL_SERVER_ERROR);
  }

  private Timestamp getCurrentTimeStamp() {
      return new Timestamp(System.currentTimeMillis());
  }

  private ErrorResponse createErrorResponse(HttpStatus status, Exception ex) {
      ErrorResponse response = new ErrorResponse();

      response.setTimestamp(getCurrentTimeStamp());
      response.setStatus(status.getReasonPhrase());
      response.setError(status.value());
      response.setMessage(ex.getMessage());
      if(logger.isDebugEnabled()) {
        response.setExceptionDetails(createDetails(ex));
      }

      return response;
  }

  private ErrorResponse createErrorResponse(HttpStatus status, Exception ex,
        String customMessage) {
      ErrorResponse response = createErrorResponse(status, ex);
      response.setMessage(customMessage);

      return response;
  }

  private ExceptionDetails createDetails(Exception ex) {
      ExceptionDetails details = new ExceptionDetails();

      details.setExceptionMessage(ex.getMessage());
      details.setExceptionName(ex.getClass().getSimpleName());

      if (ex.getCause() != null) {
        details.setCauseMessage(ex.getCause().getMessage());
        details.setExceptionCause(ex.getCause());
      }
      return details;
  }
}
