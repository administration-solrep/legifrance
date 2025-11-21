/**
 *
 */
package fr.gouv.lf.www.security.repository;

import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;
import fr.gouv.lf.engine.api.model.response.security.LoginResponse;

/**
 * @author lreignat
 *
 */
public interface SecurityRepository {

  LoginResponse login(SecurityRequest request);

}
