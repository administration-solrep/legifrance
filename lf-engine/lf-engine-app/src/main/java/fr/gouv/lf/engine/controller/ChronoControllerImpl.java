package fr.gouv.lf.engine.controller;

import fr.gouv.lf.engine.api.controller.ChronoController;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiArticleRequest;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiTextRequest;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.chrono.HasChronolegiResponse;
import fr.gouv.lf.engine.service.GetService;
import io.swagger.v3.oas.annotations.Parameter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implémentation du controlleur de d'accès aux versions de texte
 *
 * @author gsimonet
 *
 */
@RestController

public class ChronoControllerImpl implements ChronoController {

  private static final Logger logger = LoggerFactory.getLogger(ChronoControllerImpl.class);

  @Autowired
  GetService getService;

  public ChronoControllerImpl() {
      super();
  }

  @Override
  public ChronolegiResponse getVersionByTextCid(@RequestBody ChronoLegiTextRequest request) {
      logger.debug("getVersionByTextCid : {}", request.getTextCid());

      if(request.getStartYear() != null && request.getEndYear() != null) {
        return getService.getVersionByTextCidForYears(request.getTextCid(), request.getStartYear(), request.getEndYear(), request.getDateConsult());
      } else {
        return getService.getVersionByTextCid(request.getTextCid());
      }
  }

  @Override
  public ChronolegiResponse getVersionByTextCidAndElementCid(@RequestBody ChronoLegiArticleRequest request) {
      logger.debug("getVersionByTextCidAndElementCid : {} - {}", request.getTextCid(), request.getElementCid());
      return getService.getVersionByTextCidAndElementCid(request.getTextCid(), request.getElementCid());
  }

  @Override
  public HasChronolegiResponse hasVersionByTextCid(
      @Parameter(description = "Chronical ID", required =true, name="textCid", example="LEGITEXT000006070721") @PathVariable("textCid") String textCid) {
      logger.debug("hasVersionByTextCid : {}", textCid);

      return getService.hasVersionByTextCid(textCid);
  }

}
