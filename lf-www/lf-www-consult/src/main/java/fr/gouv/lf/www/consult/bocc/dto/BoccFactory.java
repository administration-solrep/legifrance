package fr.gouv.lf.www.consult.bocc.dto;

import fr.gouv.lf.engine.api.model.response.consult.ConsultBoccResponse;
import fr.gouv.lf.www.utils.ComputeDataUtils;

import java.util.Date;

public class BoccFactory {

  private BoccFactory() {
    // Constructeur prive.
  }

  public static BoccDTO buildBoccDTO(ConsultBoccResponse consultBoccResponse, Date dateReformeBocc) {
    BoccDTO boccDto = new BoccDTO();
    boolean isForGlobalBocc = consultBoccResponse.isForGlobalBocc();
    boccDto.setDisplaySize(consultBoccResponse.getDisplaySize());
    boccDto.setId(consultBoccResponse.getFileName());
    boccDto.setPathToFile(consultBoccResponse.getPathToFile());
    if (isForGlobalBocc == true && consultBoccResponse.getDateParution() != null && consultBoccResponse.getNumParution() != null) {
      boccDto.setTitle(ComputeDataUtils.computeNumParution(consultBoccResponse.getNumParution()), ComputeDataUtils.computeDateParution(consultBoccResponse.getDateParution()), dateReformeBocc);
    } else {
      boccDto.setTitle(consultBoccResponse.getTitle());
    }

    return boccDto;
  }


}
