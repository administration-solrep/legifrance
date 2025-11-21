/**
 *
 */
package fr.gouv.lf.www.consult.cnil.service;

import fr.gouv.lf.engine.api.model.request.consult.CnilConsultRequest;
import fr.gouv.lf.www.consult.cnil.dto.TextDTO;

public interface CnilConsultService {

  public TextDTO displayCnilText(CnilConsultRequest request);

  public TextDTO getCnilByAncienId(String ancienId);

}
