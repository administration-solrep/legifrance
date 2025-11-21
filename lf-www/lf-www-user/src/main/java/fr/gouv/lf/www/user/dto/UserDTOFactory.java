/**
 *
 */
package fr.gouv.lf.www.user.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;

/**
 * @author lreignat
 *
 */
public class UserDTOFactory {

  private static UserDTOFactory instance;

  private static final Logger LOGGER = LoggerFactory.getLogger(UserDTOFactory.class);

  protected UserDTOFactory() {
      super();
  }

  /**
   * Get the single instance of this factory
   *
   * @return
   */
  public static UserDTOFactory getInstance() {
      if (instance == null) {
        instance = new UserDTOFactory();
      }

      return instance;
  }

  /**
   * Build user request shared object from dto param
   *
   * @param dto
   * @return
   */
  public static UserRequest buildRequest(UserDTO dto) {

      UserRequest request = new UserRequest();
      request.setEmail(dto.getEmail());
      request.setCredentials(dto.getCredentials());
      request.setLastName(dto.getLastName());
      request.setFirstName(dto.getFirstName());

      return request;
  }

  /**
   * Create {@code UserRequest} in order to search a user by id
   *
   * @param id
   * @return
   */
  public static UserRequest buildSearchUserRequest(UserDTO dto) {
      UserRequest request = new UserRequest();
      request.setId(dto.getId());
      return request;
  }

  /**
   * Create {@code UserRequest} in order to search a user by mail
   *
   * @param mail
   * @return
   */
  public static UserRequest buildUserSearchUserByMailRequest(String mail) {
      LOGGER.info("Create search User by email request with {}", mail);
      UserRequest request = new UserRequest();
      request.setEmail(mail);
      return request;
  }

  /**
   * Map UserResponse into UserDTO object
   *
   * @param response
   * @return
   */
  public static UserDTO buildUserDTO(UserResponse response) {

      if (response.getId() == null) {
        return new UserDTO();
      }

      UserDTO dto = new UserDTO();
      dto.setId(response.getId());
      dto.setEmail(response.getMail());
      dto.setLastName(response.getLastName());
      dto.setFirstName(response.getFirstName());
      dto.setValid(response.getValid());
      dto.setConnexionDate(response.getConnexionDate());
      dto.setCreationDate(response.getCreationDate());
      dto.setLastConnexionDate(response.getLastConnexionDate());

      return dto;
  }
}
