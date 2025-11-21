package fr.gouv.lf.www.consult.debat.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.engine.api.model.request.consult.DebatParlementaireConsultRequest;
import fr.gouv.lf.www.consult.debat.dto.DebatDTO;
import fr.gouv.lf.www.consult.debat.dto.DebatFactory;
import fr.gouv.lf.www.consult.debat.repository.DebatConsultRepository;

/**
 * Classe gerant l'implementation du service de consultation d'un PDF pour un debat parlementaire.
 *
 * @author Sopra-Steria.
 *
 */
@Service
public class DebatConsultServiceImpl implements DebatConsultService {

  @Autowired
  private DebatConsultRepository debatConsultRepository;

  @Override
  public DebatDTO displayDebat(DebatParlementaireConsultRequest request) {
    return DebatFactory.buildDebatDTO(this.debatConsultRepository.displayDebat(request));
  }



}
