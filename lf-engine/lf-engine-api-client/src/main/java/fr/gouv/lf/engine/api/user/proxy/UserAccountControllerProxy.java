package fr.gouv.lf.engine.api.user.proxy;

import java.net.URI;

import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.controller.UserAccountController;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import jakarta.ws.rs.core.MediaType;

/**
 * Client api class of UserAccount proccess. This class define all methods for processing
 * UserAccount
 *
 * @author lreignat
 *
 */
public class UserAccountControllerProxy extends AbstractRestProxy implements UserAccountController {

  public static final String SERVICE_NAME = "user";
  public static final String METHOD_NAME_ROOT = "";
  public static final String METHOD_NAME_GET = "get";
  public static final String METHOD_NAME_SEARCH_MAIL = "searchByMail";
  public static final String METHOD_NAME_CREATE_MAIL = "createUser";
  public static final String METHOD_NAME_LOAD_DETAILS = "loadUserDetails";

  public UserAccountControllerProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public UserAccountControllerProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public UserResponse getUser(final UserRequest request) {
      return this.doPost(METHOD_NAME_GET, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, UserResponse.class);
  }

  /**
   * Search {@code User} with the parameter email
   *
   * @param request {@code UserRequest} with the email to search
   * @return found {@code User} if exists, {@code null} otherwise.
   */
  @Override
  public UserResponse searchUserByMail(final UserRequest request) {
      return this.doPost(METHOD_NAME_SEARCH_MAIL, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, UserResponse.class);
  }

  /**
   * Create a non valid {@code User} with just an email
   *
   * @param request {@code UserRequest} with the email to create
   * @return the new created {@code User}
   */
  @Override
  public UserResponse createUser(UserRequest request) {
      return this.doPost(METHOD_NAME_CREATE_MAIL, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, UserResponse.class);
  }
}
