package fr.gouv.lf.www.shared.legislature.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.controller.ListController;
import fr.gouv.lf.engine.api.list.proxy.ListProxy;
import fr.gouv.lf.engine.api.model.response.list.LegislaturesListResponse;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class LegislatureRepositoryImpl implements LegislatureRepository {

  private ListController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ListProxy(baseEngineURL);

  }

  @Override
  public LegislaturesListResponse listLegislatures() {
      return controllerProxy.listLegislatures();
  }

}
