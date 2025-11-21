/**
 *
 */
package fr.gouv.lf.www.security.dto;

import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;

/**
 * @author lreignat
 *
 */
public class SecurityDTOFactory {

  /**
   * Default constructor
   */
  private SecurityDTOFactory() {
      super();
  }

  public static SecurityRequest buildLoginRequest(String principal, String credential) {

      SecurityRequestBuilder builder = new SecurityRequestBuilder();

      return builder.principal(principal)
        .crendentials(credential)
        .toRequest();
  }
}
