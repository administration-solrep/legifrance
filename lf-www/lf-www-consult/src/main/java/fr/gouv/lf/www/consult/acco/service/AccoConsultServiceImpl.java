/**
 *
 */
package fr.gouv.lf.www.consult.acco.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.engine.api.model.request.consult.AccoConsultRequest;
import fr.gouv.lf.www.consult.acco.dto.AccoDTO;
import fr.gouv.lf.www.consult.acco.dto.AccoFactory;
import fr.gouv.lf.www.consult.acco.repository.AccoConsultRepository;

@Service
public class AccoConsultServiceImpl implements AccoConsultService {

  @Autowired
  private AccoConsultRepository consultRepo;



  @Override
  public AccoDTO displayAcco(AccoConsultRequest request) {

      return AccoFactory.buildTextDTO(consultRepo.displayAcco(request));
  }


}
