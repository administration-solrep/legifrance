package fr.gouv.lf.www.consult.bocc.service;

import fr.gouv.lf.engine.api.model.request.consult.BoccConsultRequest;
import fr.gouv.lf.www.consult.bocc.dto.BoccDTO;
import fr.gouv.lf.www.consult.bocc.dto.BoccFactory;
import fr.gouv.lf.www.consult.bocc.repository.IBoccConsultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Implementation de la couche de service permettant la recuperation des metadonnees
 * pour la recuperation d'un PDF BOCC.
 *
 * @author Sopra-Steria.
 */
@Service
public class BoccConsultServiceImpl implements IBoccConsultService {

  @Autowired
  private IBoccConsultRepository boccConsultRepository;

  @Value("#{new java.text.SimpleDateFormat('dd-MM-yyyy').parse('${bocc.date}')}")
  private Date dateReformeBocc;

  @Override
  public BoccDTO getBoccTextPdfMetadata(String id, boolean isForGlobalBocc) {
    BoccConsultRequest request = new BoccConsultRequest();
    request.setForGlobalBocc(isForGlobalBocc);
    request.setId(id);
    return BoccFactory.buildBoccDTO(this.boccConsultRepository.getBoccTextPdfMetadata(request), dateReformeBocc);
  }

}
