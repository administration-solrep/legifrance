/**
 *
 */
package fr.gouv.lf.www.security.dto;

import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;

/**
 * Builder for object @link
 * @author lreignat
 *
 */
public final class SecurityRequestBuilder {

  private SecurityRequest request;

  public SecurityRequestBuilder() {
      super();
      request = new SecurityRequest();
  }

  public synchronized SecurityRequest toRequest() {
      return request;
  }

  public synchronized SecurityRequestBuilder principal(String principal) {
      request.setPrincipal(principal);
      return this;
  }

  public synchronized SecurityRequestBuilder crendentials(String credentials) {
      request.setCredentials(credentials);
      return this;
  }
}
