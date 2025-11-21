package fr.gouv.lf.www.debug.dto;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.engine.api.model.response.ElasticData;

public class DebugFactory {

  private DebugFactory() {

  }

  public static List<ElasticInfoDTO> mapListESInfo(List<ElasticData> lstESData) {
      List<ElasticInfoDTO> lstDtos = null;

      if (lstESData != null) {
        lstDtos = new ArrayList<>();
        for (ElasticData data : lstESData) {
            lstDtos.add(mapESInfo(data));
        }
      }

      return lstDtos;
  }

  public static ElasticInfoDTO mapESInfo(ElasticData eSData) {

      ElasticInfoDTO dto = new ElasticInfoDTO();

      dto.setIndexName(eSData.getIndexName());
      dto.setLastIndex(eSData.getLastIndex());
      dto.setNbDoc(eSData.getNbDoc());
      dto.setUsage(eSData.getUsage());

      return dto;

  }

}
