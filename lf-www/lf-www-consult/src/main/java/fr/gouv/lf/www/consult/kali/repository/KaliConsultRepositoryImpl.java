/**
 *
 */
package fr.gouv.lf.www.consult.kali.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.ArticleCidRequest;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliTextConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliContResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class KaliConsultRepositoryImpl implements KaliConsultRepository {

  private ConsultController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ConsultProxy(baseEngineURL);
  }

  @Override
  public ConsultKaliTextResponse displayTextById(KaliTextConsultRequest request) {
      return controllerProxy.displayKaliText(request);
  }

  @Override
  public ConsultKaliContResponse displayConteneur(KaliContConsultRequest kaliContConsultRequest) {

      return controllerProxy.displayKaliCont(kaliContConsultRequest);
  }

  @Override
  public ConsultKaliContResponse displayConteneurByIdcc(KaliContConsultRequest request) {

      return controllerProxy.displayKaliContByIdcc(request);
  }

  @Override
  public ConsultKaliTextResponse displayTextBySectionId(KaliTextConsultRequest request) {

      return controllerProxy.displayKaliSection(request);
  }

  @Override
  public ConsultKaliTextResponse displayTextByArticleId(KaliTextConsultRequest request) {

      return controllerProxy.displayKaliArticle(request);
  }

  @Override
  public GetArticleResponse getArticle(ArticleRequest request) {
      return controllerProxy.getArticle(request);
  }

  @Override
  public GetListArticleResponse getArticleByCid(ArticleCidRequest request) {
      return controllerProxy.getArticleByCid(request);
  }
}
