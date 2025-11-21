package fr.gouv.lf.www.shared.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.system.helper.SessionHelper;

/**
 * This controller is useful for render all errors type on www application
 *
 * @see ErrorController
 *
 * @author lreignat
 *
 */
@Controller
public class LegiErrorControllerImpl implements LegiErrorController {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegiErrorControllerImpl.class);

  /**
   * Endpoint methode in order to render errors page
   */
  @Override
  public String renderErrorPage(HttpServletRequest req, Model model) {

      HttpStatus status = getStatus(req);
      addAttribute("isError", true, model);

      if (status == null) {
        LOGGER.warn("HTTP Status null => {}", GlobalConstants.ERROR_VIEW);
        return GlobalConstants.ERROR_VIEW;
      }

      LOGGER.debug("Gestion de l'erreur {}", status.value());
      addAttribute("statusCode", status.value(), model);

      SessionHelper.removeAttributes(req, SessionHelper.getErrorAttributeName());

      return getErrorView(req, status);
  }

  /**
   * Add Attribute on the request {@code Model}
   *
   * @param attributeName
   * @param attributeValue
   * @param model
   */
  private void addAttribute(String attributeName, Object attributeValue, Model model) {
      if (attributeValue != null) {
        model.addAttribute(attributeName, attributeValue);
      }
  }

  /**
   * Retrieve HTTP response Status for the param request
   *
   * @param req
   * @return
   */
  private HttpStatus getStatus(HttpServletRequest req) {
      Object status = req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

      if (status == null || !StringUtils.isNumeric(status.toString())) {
        return null;
      }

      return HttpStatus.resolve(Integer.parseInt(status.toString()));
  }

  /**
   * Get view name by HTTP Status
   *
   * @param req
   * @param status
   * @return
   */
  private String getErrorView(HttpServletRequest req, HttpStatus status) {

      if (status == null) {
        return GlobalConstants.ERROR_VIEW;
      }

      if (status.is4xxClientError()) {
        return getClientErrorView(status);
      }

      return getServerErrorView(status);
  }

  /**
   * Get client error view name
   *
   * @param status
   * @return
   */
  private String getClientErrorView(HttpStatus status) {
      if (HttpStatus.NOT_FOUND.equals(status)) {
        return GlobalConstants.ERROR_VIEW + "/" + HttpStatus.NOT_FOUND.value();
      }

      return GlobalConstants.ERROR_CLIENT_VIEW;

  }

  /**
   * Get server error view name
   *
   * @param status
   * @return
   */
  private String getServerErrorView(HttpStatus status) {
      if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
        return GlobalConstants.ERROR_VIEW + "/" + HttpStatus.INTERNAL_SERVER_ERROR.value();
      }

      if (HttpStatus.SERVICE_UNAVAILABLE.equals(status)) {
        return GlobalConstants.ERROR_VIEW + "/" + HttpStatus.SERVICE_UNAVAILABLE.value();
      }

      return GlobalConstants.ERROR_SERVER_VIEW;
  }

}
