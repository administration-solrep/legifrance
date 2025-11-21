package fr.gouv.lf.www.consult.acco.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.AccoConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultAccoResponse;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class AccoConsultRepositoryImpl implements AccoConsultRepository {

  private ConsultController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ConsultProxy(baseEngineURL);
  }

  @Override
  public ConsultAccoResponse displayAcco(AccoConsultRequest request) {
      return controllerProxy.displayAcco(request);
  }

}
