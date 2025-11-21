package fr.gouv.lf.www.debug.repository;

import java.util.List;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.controller.MiscController;
import fr.gouv.lf.engine.api.misc.proxy.MiscControllerProxy;
import fr.gouv.lf.engine.api.model.response.ElasticData;

@Repository
public class DebugInfoRepositoryImpl implements DebugInfoRepository {

  private static Logger logger = LoggerFactory.getLogger(DebugInfoRepositoryImpl.class);
  private MiscController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new MiscControllerProxy(baseEngineURL);

  }

  @Override
  public List<ElasticData> getElasticStatInfo() {

      List<ElasticData> lstData = null;
      try {
        lstData = controllerProxy.getElasticInfo().getLstData();
      } catch (Exception e) {
        logger.warn("Impossible de récupérer les informations de débogage d'ES", e);
      }

      return lstData;
  }

}
