/**
 *
 */
package fr.gouv.lf.www.consult.jorf.repository;

import java.util.List;

import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultWithIdEliAliasRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultWithNorRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LastNElementRequest;
import fr.gouv.lf.engine.api.model.request.consult.TableRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetTableResponse;

/**
 *
 */
public interface JorfConsultRepository {

  public ConsultJorfResponse displayJorfText(JorfConsultRequest jorfConsultRequest);

  public GetJosResponse displayJorfCont(JorfContConsultRequest jorfConsultRequest);

  public GetJorfContResponse displayLastJorfCont(LastNElementRequest request);

  public ConsultJorfResponse displayJorfTextById(JorfConsultRequest request);

  public GetTableResponse displayTableForYear(TableRequest request);

  public String getDatesWithoutJo();

  public List<String> getYearsWithoutTable();

  /**
   * <p>Methode permettant de faire appel au proxy dédié afin de faire la communication lf-www vers lf-engine
   * pour la recuperation d'un JO via l'idEli ou l'idEliAlias.</p>
   *
   * @param jorfConsultWithIdEliAliasRequest Requete de consultation du JO.
   * @return Reponse contenant le JO extrait.
   */
  public ConsultJorfResponse getJoCidWithEliOrAlias(JorfConsultWithIdEliAliasRequest jorfConsultWithIdEliAliasRequest);

  /**
   *
   * @param request
   * @return
   */
  public ConsultJorfResponse getJoWithNor(JorfConsultWithNorRequest request);

  List<String> hasServicePublicLinks(List<String> request);
}
