package fr.gouv.lf.www.exception;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.message.StringFormattedMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.resource.ResourceHttpRequestHandler;

import fr.gouv.lf.commons.core.exceptions.AbstractLegiException;
import fr.gouv.lf.commons.core.exceptions.EngineUnavailableException;
import fr.gouv.lf.commons.core.exceptions.LegiFileNotFoundExcpetion;
import fr.gouv.lf.commons.core.exceptions.LegiFileUnauthorizedExcpetion;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.debug.dto.LegiRequest;
import fr.gouv.lf.www.system.helper.SessionHelper;

@ControllerAdvice
public class FrontExceptionHandler extends ResourceHttpRequestHandler {
  private static final Logger LOGGER_HANDLER = LoggerFactory
        .getLogger(FrontExceptionHandler.class);

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  @ExceptionHandler(EngineUnavailableException.class)
  @ResponseStatus(code = HttpStatus.SERVICE_UNAVAILABLE)
  public void handleEngineUnavailableException(HttpServletRequest request,
                                               HttpServletResponse response, Exception e) throws IOException {


      // For ajax call not redirect to ERROR page
      if (request.getAttribute(GlobalConstants.AJAX_REQUEST_ATTRIBUTE_NAME) != null) {
        return;
      }

      LOGGER_HANDLER.error("Service is not available : {}", e);

      response.sendError(HttpStatus.SERVICE_UNAVAILABLE.value(), e.getMessage());
  }

  @ExceptionHandler(TechnicalException.class)
  @ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR)
  public void handleTechnicalException(HttpServletRequest request, HttpServletResponse response,
        Exception e) throws IOException {

      // For ajax call not redirect to ERROR page
      if (request.getAttribute(GlobalConstants.AJAX_REQUEST_ATTRIBUTE_NAME) != null) {
        return;
      }

      LOGGER_HANDLER.error("Technical Exception : ", e);

      response.sendError(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
  }

  @ExceptionHandler({LegiFileNotFoundExcpetion.class, NoResourceFoundException.class})
  @ResponseStatus(code = HttpStatus.NOT_FOUND)
  public void handleLegiFileNotFoundException(HttpServletRequest request,
        HttpServletResponse response, Exception e) throws IOException {

      // For ajax call not redirect to ERROR page
      if (request.getAttribute(GlobalConstants.AJAX_REQUEST_ATTRIBUTE_NAME) != null) {
        return;
      }

      LOGGER_HANDLER.error("File not found exception : ", e);

      response.sendError(HttpStatus.NOT_FOUND.value(), e.getMessage());
  }

  @ExceptionHandler(LegiFileUnauthorizedExcpetion.class)
  @ResponseStatus(code = HttpStatus.UNAUTHORIZED)
  public void handleLegiFileUnauthorizedExcpetion(HttpServletRequest request,
        HttpServletResponse response, Exception e) throws IOException {

      // For ajax call not redirect to ERROR page
      if (request.getAttribute(GlobalConstants.AJAX_REQUEST_ATTRIBUTE_NAME) != null) {
        return;
      }

      LOGGER_HANDLER.error("File unauthorized exception : ", e);

      response.sendError(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
  }

  @ExceptionHandler(AbstractLegiException.class)
  public String handleLegiException(HttpServletRequest req, HttpServletResponse response,
        Exception e) {



      LOGGER_HANDLER.debug("URL : {}; Method : {}", req.getRequestURL(), req.getMethod());

      StringFormattedMessage sfmContext = new StringFormattedMessage(
            "Contexte : [Url : %s],[Query : %s],[Header : %s]", req.getRequestURL(),
            req.getQueryString(), getHeadersInfo(req));
      LOGGER_HANDLER.error("Une erreur fonctionnelle est survenue", e);
      LOGGER_HANDLER.error(sfmContext.getFormattedMessage());

      LegiRequest legiRequest = SessionHelper.getLegiRequest(req, externalUrl).getPreviousRequest();

      LOGGER_HANDLER.debug("Retrieve LegiRequest => method : {}, url : {}", legiRequest.getMethod(),
            legiRequest.getUrl());

      SessionHelper.addErrorMessage(req, e.getMessage());

      // [ALM-529][Mantis-12746] : encoder en htmlEntities pour eviter l'exécution des scripts JS et retourner à la page d'acceuil et non à la page precedente
      //return GlobalConstants.REDIRECT + legiRequest.getUrl();
      return GlobalConstants.REDIRECT + externalUrl;
  }

  @ExceptionHandler(Exception.class)
  public String handleAll(HttpServletRequest req, Exception e) {

      StringFormattedMessage sfmContext = new StringFormattedMessage(
            "Contexte : [Url : %s],[Query : %s],[Header : %s]", req.getRequestURL(),
            req.getQueryString(), getHeadersInfo(req));
      LOGGER_HANDLER.error("{}", e.getMessage(), e);
      LOGGER_HANDLER.error(sfmContext.getFormattedMessage());
      LegiRequest legiRequest = SessionHelper.getLegiRequest(req, externalUrl).getPreviousRequest();

      SessionHelper.addErrorMessage(req, "Une erreur est survenue lors de l'exécution de votre requête");

      if (legiRequest != null) {
        LOGGER_HANDLER.debug("Retrieve LegiRequest => method : {}, url : {}", legiRequest.getMethod(),
              legiRequest.getUrl());

        return GlobalConstants.REDIRECT + legiRequest.getUrl();
      } else {
        return GlobalConstants.REDIRECT + "/";
      }

  }

  private Map<String, String> getHeadersInfo(HttpServletRequest request) {

      Map<String, String> map = new HashMap<>();

      Enumeration<String> headerNames = request.getHeaderNames();
      while (headerNames.hasMoreElements()) {
        String key = headerNames.nextElement();
        String value = request.getHeader(key);
        map.put(key, value);
      }

      return map;
  }

}
