package fr.gouv.lf.www.consult.dl.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.engine.api.model.request.consult.DossierLegislatifRequest;
import fr.gouv.lf.www.consult.dl.dto.DossierLegislatifDTO;
import fr.gouv.lf.www.consult.dl.dto.DossierLegislatifFactory;
import fr.gouv.lf.www.consult.dl.repository.DossierLegislatifConsultRepository;

@Service
public class DossierLegislatifConsultServiceImpl implements DossierLegislatifConsultService {

  @Autowired
  private DossierLegislatifConsultRepository consultRepo;

  @Override
  public DossierLegislatifDTO getDossierLegislatif(String dossierLegislatifId) {
      DossierLegislatifRequest request = new DossierLegislatifRequest();
      request.setId(dossierLegislatifId);

      return DossierLegislatifFactory.toDossierLegislatif(consultRepo.getDossierLegislatif(request));
  }

}
