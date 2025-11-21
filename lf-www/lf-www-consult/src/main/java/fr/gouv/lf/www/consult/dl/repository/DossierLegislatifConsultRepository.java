package fr.gouv.lf.www.consult.dl.repository;

import fr.gouv.lf.engine.api.model.request.consult.DossierLegislatifRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDossierLegislatifResponse;

public interface DossierLegislatifConsultRepository {

  ConsultDossierLegislatifResponse getDossierLegislatif(DossierLegislatifRequest request);

}
