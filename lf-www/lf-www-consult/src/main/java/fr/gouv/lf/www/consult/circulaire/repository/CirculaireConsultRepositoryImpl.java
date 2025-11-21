/**
 *
 */
package fr.gouv.lf.www.consult.circulaire.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.CirculaireConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCirculaireResponse;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class CirculaireConsultRepositoryImpl implements CirculaireConsultRepository {

  private ConsultController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ConsultProxy(baseEngineURL);
  }

  @Override
  public ConsultCirculaireResponse displayCirculaire(CirculaireConsultRequest request) {
      return controllerProxy.displayCirculaire(request);
  }

}
