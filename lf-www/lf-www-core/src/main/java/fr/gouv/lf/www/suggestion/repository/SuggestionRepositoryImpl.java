package fr.gouv.lf.www.suggestion.repository;

import java.util.List;

import fr.gouv.lf.engine.api.model.request.suggest.SuggestPdcRequest;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.engine.api.controller.SuggestController;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;
import fr.gouv.lf.engine.api.suggest.proxy.SuggestControllerProxy;

@Repository
public class SuggestionRepositoryImpl implements SuggestionRepository {
  private SuggestController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new SuggestControllerProxy(baseEngineURL);

  }

  @Override
  public SuggestResponse getSearchSuggestion(String userInput, List<SupplyFilter> lstFilters, boolean documentsDits) {
      SuggestSupplyRequest request = new SuggestSupplyRequest();
      request.setSearchText(userInput);
      request.setSupplies(lstFilters);
      request.setDocumentsDits(documentsDits);

      return controllerProxy.crossSearch(request);
  }

  @Override
  public SuggestAccoResponse getSiretSuggestion(String userInput) {
      SuggestRequest request = new SuggestRequest();
      request.setSearchText(userInput);
      return controllerProxy.siretRcSuggest(request);
  }

  @Override
  public SuggestResponse getPdcSuggestion(String userInput, String fond, String origin) {
      SuggestPdcRequest request = new SuggestPdcRequest();
      request.setSearchText(userInput);
      request.setFond(fond);
      request.setOrigin(origin);
      return controllerProxy.pdcSuggest(request);
  }
}
