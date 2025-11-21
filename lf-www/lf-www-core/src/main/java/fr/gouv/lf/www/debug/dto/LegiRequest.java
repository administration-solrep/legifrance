/**
 *
 */
package fr.gouv.lf.www.debug.dto;

import java.io.Serializable;

import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

/**
 * @author lreignat
 *
 */
public class LegiRequest implements Serializable {

  private static final long serialVersionUID = -4525360606367318709L;

  private RequestMethod method;
  private ModelAndView model;
  private String url;
  private LegiRequest previousRequest;

  public LegiRequest() {
      super();
  }

  public LegiRequest(String method, ModelAndView mav, String url) {
      super();
      this.method = RequestMethod.valueOf(method);
      this.model = mav;
      this.url = url;

  }

  /**
   * @return the method
   */
  public RequestMethod getMethod() {
      return method;
  }

  /**
   * @param method
   *           the method to set
   */
  public void setMethod(RequestMethod method) {
      this.method = method;
  }

  /**
   * @return the model
   */
  public ModelAndView getModel() {
      return model;
  }

  /**
   * @param model
   *           the model to set
   */
  public void setModel(ModelAndView model) {
      this.model = model;
  }

  /**
   * @return the url
   */
  public String getUrl() {
      return url;
  }

  /**
   * @param url
   *           the url to set
   */
  public void setUrl(String url) {
      this.url = url;
  }

  /**
   * @return the previousRequest
   */
  public LegiRequest getPreviousRequest() {
      return previousRequest;
  }

  /**
   * @param previousRequest
   *           the previousRequest to set
   */
  public void setPreviousRequest(LegiRequest previousRequest) {
      this.previousRequest = previousRequest;
  }

}
