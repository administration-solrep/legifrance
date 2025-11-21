/**
 *
 */
package fr.gouv.lf.www.consult.circulaire.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.engine.api.model.request.consult.CirculaireConsultRequest;
import fr.gouv.lf.www.consult.circulaire.dto.CirculaireDTO;
import fr.gouv.lf.www.consult.circulaire.dto.CirculaireFactory;
import fr.gouv.lf.www.consult.circulaire.repository.CirculaireConsultRepository;

@Service
public class CirculaireConsultServiceImpl implements CirculaireConsultService {

  @Autowired
  private CirculaireConsultRepository consultRepo;



  @Override
  public CirculaireDTO displayCirculaire(CirculaireConsultRequest request) {

      return CirculaireFactory.buildTextDTO(consultRepo.displayCirculaire(request));
  }


}
