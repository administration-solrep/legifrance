/**
 *
 */
package fr.gouv.lf.www.consult.circulaire.service;

import fr.gouv.lf.engine.api.model.request.consult.CirculaireConsultRequest;
import fr.gouv.lf.www.consult.circulaire.dto.CirculaireDTO;

public interface CirculaireConsultService {

  public CirculaireDTO displayCirculaire(CirculaireConsultRequest request);

}
