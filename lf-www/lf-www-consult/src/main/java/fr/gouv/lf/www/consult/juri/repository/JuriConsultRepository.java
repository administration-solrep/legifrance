/**
 *
 */
package fr.gouv.lf.www.consult.juri.repository;

import fr.gouv.lf.engine.api.model.request.consult.JuriConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.JuriConsultWithAncienId;
import fr.gouv.lf.engine.api.model.request.consult.JuriPlanClassementRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJuriTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListPlanClassementJuriResponse;

/**
 *
 */
public interface JuriConsultRepository {

  public ConsultJuriTextResponse displayJuriText(JuriConsultRequest juriConsultRequest);

  public ConsultJuriTextResponse getJuriWithAncienId(JuriConsultWithAncienId juriConsultRequest);

  public GetListPlanClassementJuriResponse displayJuriPlanClassement(JuriPlanClassementRequest juriConsultRequest);
}
