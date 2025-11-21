/**
 *
 */
package fr.gouv.lf.engine.api.chrono.proxy;

import java.net.URI;

import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.controller.ChronoController;
import fr.gouv.lf.engine.api.controller.EngineController;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiArticleRequest;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiTextRequest;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.chrono.HasChronolegiResponse;
import jakarta.ws.rs.core.MediaType;

/**
 *
 */
public class ChronoProxy extends AbstractRestProxy implements ChronoController, EngineController {

  public static final String SERVICE_NAME = "chrono";
  public static final String METHOD_NAME_TEXT = "textCid";
  public static final String METHOD_NAME_ARTICLE = "textCidAndElementCid";

  public ChronoProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public ChronoProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public ChronolegiResponse getVersionByTextCid(ChronoLegiTextRequest request) {
      return this.doPost(METHOD_NAME_TEXT, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ChronolegiResponse.class);
  }

  @Override
  public ChronolegiResponse getVersionByTextCidAndElementCid(ChronoLegiArticleRequest request) {
      return this.doPost(METHOD_NAME_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ChronolegiResponse.class);
  }

  @Override
  public HasChronolegiResponse hasVersionByTextCid(String textCid) {
      return this.doGet(METHOD_NAME_TEXT, new String[] { textCid }, MediaType.APPLICATION_JSON_TYPE,
            HasChronolegiResponse.class);
  }
}
