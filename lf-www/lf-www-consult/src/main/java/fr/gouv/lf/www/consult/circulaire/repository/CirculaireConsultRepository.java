/**
 *
 */
package fr.gouv.lf.www.consult.circulaire.repository;

import fr.gouv.lf.engine.api.model.request.consult.CirculaireConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCirculaireResponse;

/**
 *
 */
public interface CirculaireConsultRepository {

  public ConsultCirculaireResponse displayCirculaire(CirculaireConsultRequest request);


}
