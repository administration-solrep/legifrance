/**
 *
 */
package fr.gouv.lf.www.consult.juri.service;

import fr.gouv.lf.engine.api.model.request.consult.JuriConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.JuriPlanClassementRequest;
import fr.gouv.lf.www.consult.juri.dto.*;

public interface JuriConsultService {

  TextJuriDTO displayJuriText(JuriConsultRequest request);

  TextAdminDTO displayAdminText(JuriConsultRequest request);

  public TextJufiDTO displayJufiText(JuriConsultRequest request);

  TextConstitDTO displayConstitText(JuriConsultRequest request);

  TextDTO getJuriByAncienId (String ancienId);

  TextJuriDTO displayJuriPlanClassement(JuriPlanClassementRequest request);
}
