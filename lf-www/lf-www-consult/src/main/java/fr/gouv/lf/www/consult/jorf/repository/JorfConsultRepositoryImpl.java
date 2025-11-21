package fr.gouv.lf.www.consult.jorf.repository;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.controller.MiscController;
import fr.gouv.lf.engine.api.misc.proxy.MiscControllerProxy;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultWithIdEliAliasRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultWithNorRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LastNElementRequest;
import fr.gouv.lf.engine.api.model.request.consult.TableRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetTableResponse;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class JorfConsultRepositoryImpl implements JorfConsultRepository {

  protected ConsultController consultProxy;
  protected MiscController miscProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @PostConstruct
  protected void createProxy() {
      consultProxy = new ConsultProxy(baseEngineURL);
      miscProxy = new MiscControllerProxy(baseEngineURL);
  }

  @Override
  public ConsultJorfResponse displayJorfText(JorfConsultRequest jorfConsultRequest) {
      return consultProxy.displayJorf(jorfConsultRequest);
  }

  @Override
  public ConsultJorfResponse displayJorfTextById(JorfConsultRequest request) {
      return consultProxy.displayJorfPart(request);
  }

  @Override
  public GetJosResponse displayJorfCont(JorfContConsultRequest jorfConsultRequest) {
      return consultProxy.displayJorfCont(jorfConsultRequest);
  }

  @Override
  public GetJorfContResponse displayLastJorfCont(LastNElementRequest req) {
      return consultProxy.getLastNJo(req);
  }

  @Override
  public GetTableResponse displayTableForYear(TableRequest request) {
      return consultProxy.getTables(request);
  }

  @Override
  public String getDatesWithoutJo() {
      List<String> lstConcatenatedDates = new ArrayList<>();
      lstConcatenatedDates = getRealJOData();
      String collect = lstConcatenatedDates.stream().collect(Collectors.joining(" "));
      return collect;
  }

  @Override
  public List<String> getYearsWithoutTable() {
      List<String> lstYears = new ArrayList<>();
      lstYears = getRealTableData();
      return lstYears;
  }

  private List<String> getRealJOData() {
      DateFormat dateFormat = new SimpleDateFormat(LegifranceDateUtils.DISPLAY_FORMAT);
      return miscProxy.getDatesWithoutJo().getLstDateDisabled().stream()
            .map(date -> dateFormat.format(date))
            .collect(Collectors.toList());
  }

  private List<String> getRealTableData() {
      return miscProxy.getYearsWithoutTable().getLstYearDisabled().stream()
            .map(year -> year.toString()).collect(Collectors.toList());
  }

  @Override
  public ConsultJorfResponse getJoCidWithEliOrAlias(JorfConsultWithIdEliAliasRequest jorfConsultWithIdEliAliasRequest) {
        return consultProxy.getJoCidWithEliOrAlias(jorfConsultWithIdEliAliasRequest);
  }

  @Override
  public ConsultJorfResponse getJoWithNor(JorfConsultWithNorRequest request) {
    return this.consultProxy.getJoWithNor(request);
  }

  @Override
  public List<String> hasServicePublicLinks(List<String> request) {

      return consultProxy.hasServicePublicLinksArticle(request);
  }
}
