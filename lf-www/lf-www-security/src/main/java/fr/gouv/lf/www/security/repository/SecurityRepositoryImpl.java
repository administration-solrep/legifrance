/**
 *
 */
package fr.gouv.lf.www.security.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.commons.core.exceptions.AbstractLegiException;
import fr.gouv.lf.engine.api.controller.SecurityController;
import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;
import fr.gouv.lf.engine.api.model.response.security.LoginResponse;
import fr.gouv.lf.engine.api.security.proxy.SecurityControllerProxy;
import fr.gouv.lf.www.security.exception.LegiAuthenticationException;

/**
 * @author lreignat
 *
 */
@Repository
@Configuration
@PropertySource("classpath:application.properties")
public class SecurityRepositoryImpl implements SecurityRepository {

  private SecurityController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineUrl;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new SecurityControllerProxy(baseEngineUrl);
  }

  @Override
  public LoginResponse login(SecurityRequest request) {
      LoginResponse response;
      try {
        response = controllerProxy.login(request);
      } catch (AbstractLegiException ex) {
        throw new LegiAuthenticationException(ex.getMessage(), request.getPrincipal(), ex);
      }

      return response;
  }
}
