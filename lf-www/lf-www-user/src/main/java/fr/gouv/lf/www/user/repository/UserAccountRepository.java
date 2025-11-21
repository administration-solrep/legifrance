/**
 *
 */
package fr.gouv.lf.www.user.repository;

import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;

/**
 * @author lreignat
 *
 */
public interface UserAccountRepository {

  /**
   * Retrieve User by his id field
   * @param request
   * @return
   * @see UserRequest
   * @see UserResponse
   */
  UserResponse getUser(UserRequest request);

  /**
   * Search {@code User} corresponding on the request email param
   * @param email
   * @return found shared user object if exists, {@code null} otherwise.
   * @see UserRequest
   * @see UserResponse
   */
  UserResponse searchUserByEmail(UserRequest request);

  /**
   * Create a non valid {@code User}
   * @param user
   * @return the new created shared User object
   * @see UserRequest
   * @see UserResponse
   */
  UserResponse createUser(UserRequest request);

}
