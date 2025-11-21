package fr.gouv.lf.engine.controller;

import fr.gouv.lf.engine.api.model.request.suggest.SuggestPdcRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.engine.api.controller.SuggestController;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;
import fr.gouv.lf.engine.service.SuggestService;

/**
 * Implémentation du controlleur de suggestion
 *
 * @author gsimonet
 *
 */
@RestController
public class SuggestControllerImpl implements SuggestController {

  private static Logger logger = LoggerFactory.getLogger(SuggestControllerImpl.class);

  @Autowired
  SuggestService suggestService;

  public SuggestControllerImpl() {
      super();
  }

  @Override
  public SuggestResponse crossSearch(@RequestBody SuggestSupplyRequest request) {
      logger.debug("cross suggest : {}", request.getSearchText());

      return suggestService.suggest(request);
  }

  @Override
  public SuggestAccoResponse siretRcSuggest(@RequestBody SuggestRequest request) {
      logger.debug("siret rc suggest : {}", request.getSearchText());

      return suggestService.suggestAcco(request);
  }

  @Override
  public SuggestResponse pdcSuggest(@RequestBody SuggestPdcRequest request) {
      logger.debug("pdc suggest : {}", request.getSearchText());

      return suggestService.suggestPdc(request);
  }
}
