package fr.gouv.lf.www.consult.jorf.dto;

import java.util.ArrayList;
import java.util.List;

public class ContainerListDTO {

  private long totalResult;
  private List<ContainerDTO> lstContainers = new ArrayList<>();

  public long getTotalResult() {
      return totalResult;
  }

  public void setTotalResult(long totalResult) {
      this.totalResult = totalResult;
  }

  public List<ContainerDTO> getLstContainers() {
      return lstContainers;
  }

}
