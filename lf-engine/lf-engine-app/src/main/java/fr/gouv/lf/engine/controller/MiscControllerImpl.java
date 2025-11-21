package fr.gouv.lf.engine.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.engine.api.controller.MiscController;
import fr.gouv.lf.engine.api.model.response.ElasticDataResponse;
import fr.gouv.lf.engine.api.model.response.misc.DatesWithNoJoResponse;
import fr.gouv.lf.engine.api.model.response.misc.YearsWithNoTableResponse;
import fr.gouv.lf.engine.service.ListService;
import fr.gouv.lf.engine.service.MiscService;

@RestController
public class MiscControllerImpl implements MiscController {

  @Value("${git.build.version}")
  private String buildVersion;

  @Value("${git.branch}")
  private String branch;

  @Value("${git.commit.id}")
  private String commitId;

  @Autowired
  MiscService miscService;

  @Autowired
  ListService listService;

  @Override
  public YearsWithNoTableResponse getYearsWithoutTable() {
      YearsWithNoTableResponse response = new YearsWithNoTableResponse();
      response.getLstYearDisabled().addAll(miscService.getYearsWithoutTable());

      return response;
  }

  @Override
  public DatesWithNoJoResponse getDatesWithoutJo() {
      return (DatesWithNoJoResponse) miscService.getDatesWithoutJo();
  }

  @Override
  @ConditionalOnExpression("${information.debug.enabled:false}")
  public Map<String, String> getCommitId() {
      Map<String, String> result = new HashMap<>();
      result.put("Build version", buildVersion);
      result.put("Commit branch", branch);
      result.put("Commit id", commitId);
      return result;
  }

  @Override
  @ConditionalOnExpression("${information.debug.enabledl:false}")
  public ElasticDataResponse getElasticInfo() {
      ElasticDataResponse response = new ElasticDataResponse();

      response.setLstData(listService.getInfoOnAllIndex());

      return response;
  }

}
