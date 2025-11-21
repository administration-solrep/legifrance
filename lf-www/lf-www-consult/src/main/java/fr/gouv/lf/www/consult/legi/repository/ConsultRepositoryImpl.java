/**
 *
 */
package fr.gouv.lf.www.consult.legi.repository;

import fr.gouv.lf.engine.api.model.request.consult.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.engine.api.chrono.proxy.ChronoProxy;
import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ChronoController;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.controller.SearchController;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiArticleRequest;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiTextRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.chrono.HasChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListSectionResponse;
import fr.gouv.lf.engine.api.model.response.consult.RelatedLinksArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.ServicePublicLinksArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.SectionsRevisionArticleResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchNearestVersionResponse;
import fr.gouv.lf.engine.api.search.proxy.SearchControllerProxy;

import java.util.List;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class ConsultRepositoryImpl implements ConsultRepository {

  private ConsultController controllerProxy;
  private SearchController searchControllerProxy;

  private ChronoController chronoProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ConsultProxy(baseEngineURL);
      chronoProxy = new ChronoProxy(baseEngineURL);
      searchControllerProxy = new SearchControllerProxy(baseEngineURL);
  }

  @Override
  public ConsultTextResponse displayLawDecree(LawDecreeConsultRequest lawDecreeConsultRequest) {
      return controllerProxy.displayLawDecree(lawDecreeConsultRequest);
  }

  @Override
  public ConsultTextResponse displayJorf(JorfConsultRequest jorfConsultRequest) {
      return controllerProxy.displayJorf(jorfConsultRequest);
  }

  @Override
  public ConsultTextResponse displayCode(CodeConsultRequest codeConsultRequest) {
      return controllerProxy.displayCode(codeConsultRequest);
  }

  @Override
  public ConsultTextResponse displayTextTableOfContents(LegiSommaireConsultRequest legiSommaireConsultRequest) {
      return controllerProxy.displayTextTableOfContents(legiSommaireConsultRequest);
  }

  @Override
  public ChronolegiResponse getChronolegiText(ChronoLegiTextRequest request) {
      return chronoProxy.getVersionByTextCid(request);
  }

  @Override
  public HasChronolegiResponse hasChronolegiText(String textCid) {
      return chronoProxy.hasVersionByTextCid(textCid);
  }

  @Override
  public ChronolegiResponse getChronolegiArticle(ChronoLegiArticleRequest request) {
      return chronoProxy.getVersionByTextCidAndElementCid(request);
  }

  @Override
  public SectionsRevisionArticleResponse getOldAndNewTexts(ConcordanceLinksRequest request) {
      return controllerProxy.displayConcordanceLinksArticle(request);
  }

  @Override
  public SectionsRevisionArticleResponse getArticleSameNum(SameNumArticleRequest request) {
      return controllerProxy.displaySameNumArticle(request);
  }

  @Override
  public RelatedLinksArticleResponse getRelatedLinks(RelatedLinksArticleRequest request) {

      return controllerProxy.displayRelatedLinksArticle(request);
  }

  @Override
  public ServicePublicLinksArticleResponse getServicePublicLinks(ServicePublicLinksArticleRequest request) {

      return controllerProxy.displayServicePublicLinksArticle(request);
  }

  @Override
  public List<String> hasServicePublicLinks(List<String> request) {

      return controllerProxy.hasServicePublicLinksArticle(request);
  }

  @Override
  public ConsultTextResponse displayTextById(LegiConsultRequest request) {
      return controllerProxy.displayLegiPart(request);
  }

  @Override
  public ConsultTextResponse displayJorfTextById(JorfConsultRequest request) {

      return controllerProxy.displayJorfPart(request);
  }

  @Override
  public GetArticleResponse getArticle(ArticleRequest request) {
      return controllerProxy.getArticle(request);
  }

  @Override
  public SearchNearestVersionResponse getNearestVersion(SearchNearestVersionRequest request) {
      return searchControllerProxy.searchNearestVersion(request);
  }


  @Override
  public SearchCanonicalVersionResponse getCanonicalVersion(SearchCanonicalVersionRequest request) {
    return searchControllerProxy.searchCanonicalVersion(request);
  }


  @Override
  public SearchCanonicalArticleVersionResponse getCanonicalArticleVersion(ArticleRequest request) {
    return searchControllerProxy.searchCanonicalArticleVersion(request);
  }



  @Override
  public GetListArticleResponse getArticleByCid(ArticleCidRequest request) {
      return controllerProxy.getArticleByCid(request);
  }

  @Override
  public GetListSectionResponse getSectionByCid(SectionCidRequest request) {
      return controllerProxy.getSectionByCid(request);
  }

  @Override
  public GetArticleResponse getArticleWithIdEliOrAlias(ArticleIdEliOrAliasRequest request) {
    return this.controllerProxy.getArticleWithIdEliOrAlias(request);
  }

  @Override
  public ConsultTextResponse getCodeWithAncienId(CodeConsultWithAncienId request) {
    return this.controllerProxy.getCodeWithAncienId(request);
  }

  @Override
  public GetArticleResponse getArticleWithIdAndNum(ArticleConsultWithIdAndNum request) {
    return this.controllerProxy.getArticleWithIdAndNum(request);
  }

}
