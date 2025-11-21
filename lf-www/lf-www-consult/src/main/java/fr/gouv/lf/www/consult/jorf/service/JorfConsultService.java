/**
 *
 */
package fr.gouv.lf.www.consult.jorf.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.www.consult.jorf.dto.ContainerDTO;
import fr.gouv.lf.www.consult.jorf.dto.ContainerListDTO;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.dto.TableDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

public interface JorfConsultService {

  public JorfTextDTO displayJorfText(String textCid);

  public JorfTextDTO displayJorfText(String textCid, String searchedString);

  public ContainerListDTO displayJorfCont(Optional<String> year, Optional<String> month,
        Optional<String> day, Optional<String> num, Integer page, Integer pageSize);

  public ContainerListDTO displayJorfCont(String id, Integer page, Integer pageSize);

  public JorfTextDTO displayJorfTextById(JorfConsultRequest request);

  public ContainerListDTO displayLastJorfCont(Integer nbToDisplay);

  public ContainerListDTO displayJorfPeriod(DatePeriod period, Integer page, Integer pageSize);

  public Map<String, List<TableDTO>> displayTableForYear(Integer startYear, Integer endYear);

  public String getDatesWithoutJo();

  public List<String> getListYearWithTable();

  /**
   * Methode permettant de recuperer le contenu d'un JO a partir de son idEli ou idEliAlias.
   *
   * @param textidEliOrAlias IdEli ou IdEliAlias present dans l'URL de requete.
   * @return Le contenu du JO cible.
   */
  public JorfTextDTO getJoCidWithEliOrAlias (String textidEliOrAlias);

  /**
   *
   * @param nor
   * @return
   */
  public JorfTextDTO getJoByNor(String nor);

  public ContainerDTO getContainerById(String id);

  List<String> hasServicePublicLinksArticle(List<String> articleCid);

  public List<String> getCidArticlesChildsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids);

  public SectionDTO setComporteLiensServicePublic(SectionDTO elementCourant, List<String> response, boolean isFullMatchArticles);

}
