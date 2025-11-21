package fr.gouv.lf.www.consult.debat.repository;

import fr.gouv.lf.engine.api.model.request.consult.DebatParlementaireConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDebatResponse;

public interface DebatConsultRepository {
  /**
   *
   * @param request
   * @return
   */
  ConsultDebatResponse displayDebat(DebatParlementaireConsultRequest request);
}
