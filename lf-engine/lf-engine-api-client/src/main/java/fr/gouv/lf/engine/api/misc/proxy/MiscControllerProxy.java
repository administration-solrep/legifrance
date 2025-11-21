package fr.gouv.lf.engine.api.misc.proxy;

import java.net.URI;
import java.util.Map;

import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.controller.MiscController;
import fr.gouv.lf.engine.api.model.response.ElasticDataResponse;
import fr.gouv.lf.engine.api.model.response.misc.DatesWithNoJoResponse;
import fr.gouv.lf.engine.api.model.response.misc.YearsWithNoTableResponse;
import jakarta.ws.rs.core.MediaType;

public class MiscControllerProxy extends AbstractRestProxy implements MiscController {

  private static final String SERVICE_NAME = "misc";
  private static final String METHOD_NAME_YEARS_WITHOUT_TABLE = "yearsWithoutTable";
  private static final String METHOD_NAME_DATES_WITHOUT_JO = "datesWithoutJo";
  public static final String METHOD_NAME_ELASTIC_INFO = "elasticInfo";

  public MiscControllerProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public MiscControllerProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public YearsWithNoTableResponse getYearsWithoutTable() {
      return this.doGet(METHOD_NAME_YEARS_WITHOUT_TABLE, null, MediaType.APPLICATION_JSON_TYPE, YearsWithNoTableResponse.class);
  }

  @Override
  public DatesWithNoJoResponse getDatesWithoutJo() {

      return this.doGet(METHOD_NAME_DATES_WITHOUT_JO, null, MediaType.APPLICATION_JSON_TYPE, DatesWithNoJoResponse.class);
  }

  @Override
  public Map<String, String> getCommitId() {

      return null;
  }

  @Override
  public ElasticDataResponse getElasticInfo() {

      return this.doGet(METHOD_NAME_ELASTIC_INFO, MediaType.APPLICATION_JSON_TYPE,
            ElasticDataResponse.class);
  }

}
