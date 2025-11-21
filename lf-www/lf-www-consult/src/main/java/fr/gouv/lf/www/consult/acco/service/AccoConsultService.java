/**
 *
 */
package fr.gouv.lf.www.consult.acco.service;

import fr.gouv.lf.engine.api.model.request.consult.AccoConsultRequest;
import fr.gouv.lf.www.consult.acco.dto.AccoDTO;

public interface AccoConsultService {

  public AccoDTO displayAcco(AccoConsultRequest request);

}
