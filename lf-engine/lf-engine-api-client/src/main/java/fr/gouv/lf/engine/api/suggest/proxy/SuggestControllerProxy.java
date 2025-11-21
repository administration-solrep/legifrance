package fr.gouv.lf.engine.api.suggest.proxy;

import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.controller.SuggestController;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestPdcRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;
import jakarta.ws.rs.core.MediaType;

public class SuggestControllerProxy extends AbstractRestProxy implements SuggestController {

  private static final String METHOD_NAME_ROOT = "";
  private static final String METHOD_NAME_SIRET_RC_ACCO = "acco";
  private static final String METHOD_NAME_PDC = "pdc";
  public static final String SERVICE_NAME = "suggest";

  public SuggestControllerProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public SuggestResponse crossSearch(SuggestSupplyRequest request) {
      return this.doPost(METHOD_NAME_ROOT, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, SuggestResponse.class);
  }

  @Override
  public SuggestAccoResponse siretRcSuggest(SuggestRequest request) {
      return this.doPost(METHOD_NAME_SIRET_RC_ACCO, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, SuggestAccoResponse.class);
  }

  @Override
  public SuggestResponse pdcSuggest(SuggestPdcRequest request) {
      return this.doPost(METHOD_NAME_PDC, null, MediaType.APPLICATION_JSON_TYPE, request,
              MediaType.APPLICATION_JSON_TYPE, SuggestResponse.class);
  }
}
