/**
 *
 */
package fr.gouv.lf.www.consult.juri.repository;

import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.JuriConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.JuriConsultWithAncienId;
import fr.gouv.lf.engine.api.model.request.consult.JuriPlanClassementRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJuriTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListPlanClassementJuriResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class JuriConsultRepositoryImpl implements JuriConsultRepository {

  private ConsultController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ConsultProxy(baseEngineURL);
  }

  @Override
  public ConsultJuriTextResponse displayJuriText(JuriConsultRequest juriConsultRequest) {
      return controllerProxy.displayJuri(juriConsultRequest);
  }

  @Override
  public ConsultJuriTextResponse getJuriWithAncienId(JuriConsultWithAncienId juriConsultRequest) {
    return this.controllerProxy.getJuriWithAncienId(juriConsultRequest);
  }

  @Override
  public GetListPlanClassementJuriResponse displayJuriPlanClassement(JuriPlanClassementRequest juriConsultRequest) {
      return this.controllerProxy.displayJuriPlanClassement(juriConsultRequest);
  }
}
