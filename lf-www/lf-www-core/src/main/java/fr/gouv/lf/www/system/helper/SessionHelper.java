/**
 *
 */
package fr.gouv.lf.www.system.helper;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.www.debug.dto.LegiRequest;

/**
 * @author lreignat
 *
 */
public final class SessionHelper {

  private static final String LEGI_REQUEST = "legiRequest";
  private static final String ERROR_REQUEST_FIELD = "errorMsg";
  private static final String DEFAULT_VIEW_NAME = "welcome";
  private static final String LOGIN_ON_ERROR = "PRINCIPAL_ON_ERROR";

  private SessionHelper() {
      super();
  }

  /**
   * Return the HttpSession linked to the request
   *
   * @param request
   * @return
   */
  public static final HttpSession getSession(HttpServletRequest request) {
      return request.getSession(true);
  }

  /**
   * Return the legi request attribute name
   *
   * @return
   */
  public static final String getRequestAttributeName() {
      return LEGI_REQUEST;
  }

  /**
   * Return the error attribute name
   *
   * @return
   */
  public static final String getErrorAttributeName() {
      return ERROR_REQUEST_FIELD;
  }

  /**
   * Return the default view
   *
   * @return
   */
  public static final String getDefaultViewAttributeName() {
      return DEFAULT_VIEW_NAME;
  }

  public static final String getLoginErrorAttributeName() {
      return LOGIN_ON_ERROR;
  }

  /**
   * Return the LegiRequest object currently store in the session
   *
   * @param session
   * @return
   */
  public static final LegiRequest getLegiRequest(HttpServletRequest request, String externalUrl) {
      return getLegiRequestOrDefault(request, externalUrl);
  }

  /**
   * Add the LegiRequest param object in the session
   *
   * @param request
   * @param currentRequest
   */
  public static final void addLegiRequest(HttpServletRequest request, LegiRequest currentRequest,
        String externalUrl) {
      LegiRequest previousRequest = getLegiRequest(request, externalUrl);
      currentRequest.setPreviousRequest(previousRequest);
      currentRequest.setModel(previousRequest.getModel());

      request.getSession(true).setAttribute(getRequestAttributeName(), currentRequest);
  }

  /**
   * Return the LegiRequest object curently store in the session or default request.
   *
   * Default request is GET request to "/"
   *
   * @param request
   * @return
   */
private static final LegiRequest getLegiRequestOrDefault(HttpServletRequest request,
      String externalUrl) {
      HttpSession session = request.getSession(false);

      LegiRequest defaultRequest = new LegiRequest(RequestMethod.GET.name(),
            new ModelAndView(DEFAULT_VIEW_NAME), externalUrl);

      LegiRequest sessionRequest = null;
      if(session != null) {
        sessionRequest = (LegiRequest) session.getAttribute(getRequestAttributeName());
      }

      if (sessionRequest == null) {
        sessionRequest = defaultRequest;
      }

      if (sessionRequest.getPreviousRequest() == null) {
        sessionRequest.setPreviousRequest(defaultRequest);
      }

      return sessionRequest;
  }

  /**
   * Return the error message currently store in the session
   *
   * @param request
   * @return
   */
  public static final String getErrorMessage(HttpServletRequest request) {
      return (String) request.getSession(true).getAttribute(getErrorAttributeName());
  }

  /**
   * Add error message in the sesison
   *
   * @param request
   * @param errorMessage
   */
  public static final void addErrorMessage(HttpServletRequest request, String errorMessage) {
      request.getSession(true).setAttribute(getErrorAttributeName(), errorMessage);
  }

  /**
   * Return the login error message currently store in the session
   *
   * @param request
   * @return
   */
  public static final String getLoginError(HttpServletRequest request) {
      return (String) request.getSession(true).getAttribute(getLoginErrorAttributeName());
  }

  /**
   * Add login error message in the session
   *
   * @param request
   * @param loginError
   */
  public static final void addLoginError(HttpServletRequest request, String loginError) {
      request.getSession(true).setAttribute(getLoginErrorAttributeName(), loginError);
  }

  /**
   * Retrieve the model store into the current session {@code LegiRequest} object
   *
   * @param request
   * @return
   */
  public static final Map<String, Object> getLegiRequestModel(HttpServletRequest request,
        String externalUrl) {
      ModelAndView mav = getLegiRequest(request, externalUrl).getModel();

      if (mav == null) {
        return new HashMap<>();
      }

      return mav.getModel();
  }

  /**
   * Fill the current request Model with the session model
   *
   * @param session
   * @param model
   */
  public static final void fillModel(HttpServletRequest request, Model model, String externalUrl) {

      model.addAllAttributes(getLegiRequestModel(request, externalUrl));
      addSessionAttributesToModel(request, model, getLoginErrorAttributeName(),
            getErrorAttributeName());

  }

  /**
   * Add session attributes on the model
   *
   * If attribute dosen't exists on session then he hasn't added to the model. Else the session
   * attribute will be remove after he has been added to the model
   *
   * @param request
   * @param model
   * @param attributeNames
   */
  private static final void addSessionAttributesToModel(HttpServletRequest request, Model model,
        String... attributeNames) {
      HttpSession session = request.getSession(true);

      for (String attributeName : attributeNames) {
        Object value = session.getAttribute(attributeName);
        if (value != null) {
            model.addAttribute(attributeName, value);
            session.removeAttribute(attributeName);
        }
      }
  }

  public static final void removeAttributes(HttpServletRequest request, String... attributeNames) {
      HttpSession session = request.getSession(true);
      for (String attributeName : attributeNames) {
        session.removeAttribute(attributeName);
      }
  }

  public static final void clearLegiRequestModel(HttpServletRequest request, String externalUrl) {
      getLegiRequestModel(request, externalUrl).clear();
  }

  // if(sessionRequest!=null)
  //
  // {
  // fillModel(sessionRe)
  // Map<String, Object> sessionModel = getSessionModel(sessionRequest);
  // if (model != null) {
  // model.addAllAttributes(sessionModel);
  // }
  // }
  // }

  // public static final void fillModel(HttpServletRequest request, Model model) {
  // HttpSession currentSession = request.getSession();
  // fillModel(currentSession, model);
  //
  // Object loginOnError = currentSession.getAttribute(LOGIN_ON_ERROR);
  // if (loginOnError != null) {
  // model.addAttribute(getErrorAttributeName(),
  // currentSession.getAttribute(getErrorAttributeName()));
  // currentSession.removeAttribute(getErrorAttributeName());
  //
  // model.addAttribute("login", currentSession.getAttribute(LOGIN_ON_ERROR));
  // currentSession.removeAttribute(LOGIN_ON_ERROR);
  //
  // }
  //
  // }

  // public static final void fillSessionModel(HttpServletRequest request,
  // boolean clearSessionModel) {
  // Map<String, Object> sessionModel = getSessionModel(request.getSession());
  //
  // if (clearSessionModel) {
  // sessionModel.clear();
  // }
  //
  // for (String currentAttributeName : Collections.list(request.getAttributeNames())) {
  // sessionModel.put(currentAttributeName, request.getAttribute(currentAttributeName));
  // }
  // }
}
