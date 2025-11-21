package fr.gouv.lf.www.debug.repository;

import java.util.List;

import fr.gouv.lf.engine.api.model.response.ElasticData;

public interface DebugInfoRepository {

  public List<ElasticData> getElasticStatInfo();

}
