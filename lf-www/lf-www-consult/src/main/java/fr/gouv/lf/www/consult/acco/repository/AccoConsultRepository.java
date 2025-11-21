/**
 *
 */
package fr.gouv.lf.www.consult.acco.repository;

import fr.gouv.lf.engine.api.model.request.consult.AccoConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultAccoResponse;

/**
 *
 */
public interface AccoConsultRepository {

  public ConsultAccoResponse displayAcco(AccoConsultRequest request);


}
