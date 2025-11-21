/**
 *
 */
package fr.gouv.lf.www.consult.juri.service;

import fr.gouv.lf.engine.api.model.request.consult.JuriPlanClassementRequest;
import fr.gouv.lf.www.consult.juri.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.engine.api.model.request.consult.CodeConsultWithAncienId;
import fr.gouv.lf.engine.api.model.request.consult.JuriConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.JuriConsultWithAncienId;
import fr.gouv.lf.www.consult.juri.repository.JuriConsultRepository;
import fr.gouv.lf.www.consult.legi.dto.LODAFactory;

@Service
public class JuriConsultServiceImpl implements JuriConsultService {

  @Autowired
  private JuriConsultRepository consultRepo;



  @Override
  public TextJuriDTO displayJuriText(JuriConsultRequest request) {

      return JuriFactory.buildJuriTextDTO(consultRepo.displayJuriText(request));
  }



  @Override
  public TextAdminDTO displayAdminText(JuriConsultRequest request) {
      return JuriFactory.buildAdminTextDTO(consultRepo.displayJuriText(request));
  }



  @Override
  public TextJufiDTO displayJufiText(JuriConsultRequest request) {
      return JuriFactory.buildJufiTextDTO(consultRepo.displayJuriText(request));
  }



  @Override
  public TextConstitDTO displayConstitText(JuriConsultRequest request) {
      return JuriFactory.buildConstitTextDTO(consultRepo.displayJuriText(request));
  }

  public TextDTO getJuriByAncienId (String ancienId) {
    JuriConsultWithAncienId request = new JuriConsultWithAncienId(ancienId);
    return JuriFactory.buildTextDTO(consultRepo.getJuriWithAncienId(request));
  }

  @Override
  public TextJuriDTO displayJuriPlanClassement(JuriPlanClassementRequest request) {
      return JuriFactory.buildJuriPlanClassementDTO(consultRepo.displayJuriPlanClassement(request));
  }
}
