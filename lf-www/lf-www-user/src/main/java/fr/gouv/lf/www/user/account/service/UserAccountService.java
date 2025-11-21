/**
 *
 */
package fr.gouv.lf.www.user.account.service;

import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.www.user.dto.UserDTO;

/**
 * User account service class Use in order to query / create or update a {@code User}
 *
 * @author lreignat
 *
 */
public interface UserAccountService {

  /**
   * Get the existing user by his id field
   *
   * @param dto
   * @return
   */
  UserDTO getUser(UserDTO dto);

  /**
   * Test if an {@code User} with the parameter email already exist
   *
   * @param email
   * @return false if there is no existing {@code User} with this parameter email, true otherwise
   */
  UserDTO getUserIfExists(UserRequest request);

  /**
   * Create a non valid {@code User}
   *
   * @param User
   *           DTO
   * @return the new created {@code User}
   */
  UserDTO createUser(UserRequest request);

}
