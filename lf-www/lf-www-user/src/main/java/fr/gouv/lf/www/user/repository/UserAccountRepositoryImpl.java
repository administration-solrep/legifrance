package fr.gouv.lf.www.user.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.controller.UserAccountController;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import fr.gouv.lf.engine.api.user.proxy.UserAccountControllerProxy;

/**
 * Default implementation of {@code UserAccountRepository}
 * @author lreignat
 *
 */

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class UserAccountRepositoryImpl implements UserAccountRepository {

  private UserAccountController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new UserAccountControllerProxy(baseEngineURL);

  }

  @Override
  public UserResponse getUser(UserRequest request) {
      return controllerProxy.getUser(request);
  }


  @Override
  public UserResponse searchUserByEmail(UserRequest request) {
      return controllerProxy.searchUserByMail(request);
  }

  @Override
  public UserResponse createUser(UserRequest request ) {
    return controllerProxy.createUser(request);
  }
}
