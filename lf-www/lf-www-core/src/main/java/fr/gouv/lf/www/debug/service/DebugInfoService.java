package fr.gouv.lf.www.debug.service;

import java.util.List;

import fr.gouv.lf.www.debug.dto.ElasticInfoDTO;

public interface DebugInfoService {

  public List<ElasticInfoDTO> getElasticStatInfo();
}
