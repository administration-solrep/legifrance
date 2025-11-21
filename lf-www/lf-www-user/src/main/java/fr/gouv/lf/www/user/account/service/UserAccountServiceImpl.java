/**
 *
 */
package fr.gouv.lf.www.user.account.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import fr.gouv.lf.www.user.dto.UserDTO;
import fr.gouv.lf.www.user.dto.UserDTOFactory;
import fr.gouv.lf.www.user.repository.UserAccountRepository;

/**
 * Default implementation of {@code UserAccountService} interface
 *
 * @author lreignat
 *
 */
@Service
public class UserAccountServiceImpl implements UserAccountService {

  @Autowired
  private UserAccountRepository repository;

  /**
   * @see fr.gouv.lf.www.user.account.service.UserAccountService#getUserIfExists(UserRequest)
   */
  @Override
  public UserDTO getUserIfExists(UserRequest request) {
      if (StringUtils.isBlank(request.getEmail())) {
        return null;
      }

      // Creation de la request ES
      UserResponse apiResponse = repository
            .searchUserByEmail(UserDTOFactory.buildUserSearchUserByMailRequest(request.getEmail()));

      if (apiResponse.getId() == null) {
        return null;
      }

      return UserDTOFactory.getInstance().buildUserDTO(apiResponse);
  }

  /**
   * @see fr.gouv.lf.www.user.account.service.UserAccountService#createUser(UserRequest)
   */
  @Override
  public UserDTO createUser(UserRequest request) {
      return UserDTOFactory.getInstance().buildUserDTO(repository.createUser(request));
  }

  /**
   * @see fr.gouv.lf.www.user.account.service.UserAccountService#getUser(UserDTO)
   */
  @Override
  public UserDTO getUser(UserDTO dto) {
      return UserDTOFactory.getInstance()
            .buildUserDTO(repository.getUser(UserDTOFactory.buildSearchUserRequest(dto)));
  }

}
