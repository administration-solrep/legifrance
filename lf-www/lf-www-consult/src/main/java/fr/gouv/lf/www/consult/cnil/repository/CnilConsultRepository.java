/**
 *
 */
package fr.gouv.lf.www.consult.cnil.repository;

import fr.gouv.lf.engine.api.model.request.consult.CnilConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.CnilConsultWithAncienId;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCnilTextResponse;

/**
 *
 */
public interface CnilConsultRepository {

  public ConsultCnilTextResponse displayCnilText(CnilConsultRequest cnilConsultRequest);

  public ConsultCnilTextResponse getCnilWithAncienId(CnilConsultWithAncienId cnilConsultRequest);

}
