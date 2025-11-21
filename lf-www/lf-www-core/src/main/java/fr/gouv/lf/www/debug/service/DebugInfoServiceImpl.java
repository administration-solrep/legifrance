package fr.gouv.lf.www.debug.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.www.debug.dto.DebugFactory;
import fr.gouv.lf.www.debug.dto.ElasticInfoDTO;
import fr.gouv.lf.www.debug.repository.DebugInfoRepository;

@Service
public class DebugInfoServiceImpl implements DebugInfoService {

  @Autowired
  protected DebugInfoRepository debugInfoRepository;

  @Override
  public List<ElasticInfoDTO> getElasticStatInfo() {

      return DebugFactory.mapListESInfo(debugInfoRepository.getElasticStatInfo());
  }

}
