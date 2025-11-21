package fr.gouv.lf.www.list.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.engine.api.controller.ListController;
import fr.gouv.lf.engine.api.controller.SearchController;
import fr.gouv.lf.engine.api.list.proxy.ListProxy;
import fr.gouv.lf.engine.api.model.request.list.BodmrListRequest;
import fr.gouv.lf.engine.api.model.request.list.CodeListRequest;
import fr.gouv.lf.engine.api.model.request.list.ConventionsListRequest;
import fr.gouv.lf.engine.api.model.request.list.DebatsParlementairesListRequest;
import fr.gouv.lf.engine.api.model.request.list.DocsAdminsListRequest;
import fr.gouv.lf.engine.api.model.request.list.DossiersLegislatifsRequest;
import fr.gouv.lf.engine.api.model.request.list.LODAListRequest;
import fr.gouv.lf.engine.api.model.request.list.QuestionsEcritesParlementairesListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccAndTextListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.GlobalBoccListRequest;
import fr.gouv.lf.engine.api.model.response.list.BodmrListResponse;
import fr.gouv.lf.engine.api.model.response.list.CodeListResponse;
import fr.gouv.lf.engine.api.model.response.list.ConventionsListResponse;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.DocsAdminsListResponse;
import fr.gouv.lf.engine.api.model.response.list.DossiersLegislatifsListResponse;
import fr.gouv.lf.engine.api.model.response.list.LODAListResponse;
import fr.gouv.lf.engine.api.model.response.list.LegislaturesListResponse;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.search.proxy.SearchControllerProxy;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class ListRepositoryImpl implements ListRepository {

  private ListController controllerProxy;

  private SearchController searchcontrollerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new ListProxy(baseEngineURL);
      searchcontrollerProxy = new SearchControllerProxy(baseEngineURL);

  }

  @Override
  public CodeListResponse listCode(CodeListRequest request) {
      return controllerProxy.listCode(request);
  }

  @Override
  public LODAListResponse listLoda(LODAListRequest request) {
      return controllerProxy.listLODA(request);
  }

  @Override
  public ConventionsListResponse listIDCC(ConventionsListRequest request) {
      return controllerProxy.listConventions(request);
  }

  @Override
  public LegislaturesListResponse listLegislatures() {
      return controllerProxy.listLegislatures();
  }

  @Override
  public DossiersLegislatifsListResponse listDossiersLegislatifs(
        DossiersLegislatifsRequest request) {
      return controllerProxy.listDossiersLegislatifs(request);
  }

  @Override
  public DocsAdminsListResponse listDocAdmin(DocsAdminsListRequest request) {

      return controllerProxy.listDocsAdmins(request);
  }

  @Override
  public SearchResponseDTO listCirc(SearchRequestDTO request) {

      return searchcontrollerProxy.search(request);
  }

  @Override
  public SearchResponseDTO listAcco(SearchRequestDTO request) {
      return searchcontrollerProxy.search(request);
  }

  @Override
  public DebatsParlementairesListResponse listDebatsParlementaires(DebatsParlementairesListRequest request) {
    return this.controllerProxy.listDebatsParlementaires(request);
  }

  @Override
  public QuestionsEcritesParlementairesListResponse listQuestionsEcritesParlementaires(QuestionsEcritesParlementairesListRequest request) {
    return this.controllerProxy.listQuestionsEcrites(request);
  }

  @Override
  public BoccGlobalListResponse listBocc(GlobalBoccListRequest request) {
    return this.controllerProxy.listBocc(request);
  }

  @Override
  public BoccGlobalListResponse listBoccsAndTexts(BoccAndTextListRequest request) {
    return this.controllerProxy.listBoccsAndTexts(request);
  }

  @Override
  public BoccTextsListResponse listTextsBocc(BoccListRequest request) {
    return this.controllerProxy.listTextsBocc(request);
  }

  @Override
  public BodmrListResponse listBodmr(BodmrListRequest request) {
    return this.controllerProxy.listBodmr(request);
  }
}
