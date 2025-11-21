package fr.gouv.lf.www.consult.bocc.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.BoccConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultBoccResponse;

/**
 * Implementation de la couche de repository permettant la recuperation des metadonnees
 * pour la recuperation d'un PDF BOCC.
 *
 * @author Sopra-Steria.
 */
@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class BoccConsultRepositoryImpl implements IBoccConsultRepository {

  private ConsultController controllerProxy;
  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
    controllerProxy = new ConsultProxy(baseEngineURL);
  }

  @Override
  public ConsultBoccResponse getBoccTextPdfMetadata(BoccConsultRequest request) {
    return this.controllerProxy.getBoccTextPdfMetadata(request);
  }
}
