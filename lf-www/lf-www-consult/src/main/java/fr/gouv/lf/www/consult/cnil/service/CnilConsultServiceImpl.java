/**
 *
 */
package fr.gouv.lf.www.consult.cnil.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.engine.api.model.request.consult.CnilConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.CnilConsultWithAncienId;
import fr.gouv.lf.www.consult.cnil.dto.CnilFactory;
import fr.gouv.lf.www.consult.cnil.dto.TextDTO;
import fr.gouv.lf.www.consult.cnil.repository.CnilConsultRepository;

@Service
public class CnilConsultServiceImpl implements CnilConsultService {

  @Autowired
  private CnilConsultRepository consultRepo;



  @Override
  public TextDTO displayCnilText(CnilConsultRequest request) {

      return CnilFactory.buildTextDTO(consultRepo.displayCnilText(request));
  }

  @Override
  public TextDTO getCnilByAncienId(String ancienId) {
    CnilConsultWithAncienId request = new CnilConsultWithAncienId(ancienId);
    return CnilFactory.buildTextDTO(consultRepo.getCnilWithAncienId(request));
  }
}
