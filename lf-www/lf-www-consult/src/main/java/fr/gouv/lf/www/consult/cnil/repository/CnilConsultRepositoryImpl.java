/**
 *
 */
package fr.gouv.lf.www.consult.cnil.repository;

import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.CnilConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.CnilConsultWithAncienId;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCnilTextResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class CnilConsultRepositoryImpl implements CnilConsultRepository {

  private ConsultController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ConsultProxy(baseEngineURL);
  }

  @Override
  public ConsultCnilTextResponse displayCnilText(CnilConsultRequest cnilConsultRequest) {
      return controllerProxy.displayCnil(cnilConsultRequest);
  }


  @Override
  public ConsultCnilTextResponse getCnilWithAncienId(CnilConsultWithAncienId cnilConsultRequest) {
    return this.controllerProxy.getCnilWithAncienId(cnilConsultRequest);
  }
}
