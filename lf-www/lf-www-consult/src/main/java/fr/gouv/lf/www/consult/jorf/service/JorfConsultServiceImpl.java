/**
 *
 */
package fr.gouv.lf.www.consult.jorf.service;

import java.util.*;
import java.util.stream.Collectors;

import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultWithIdEliAliasRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultWithNorRequest;
import fr.gouv.lf.engine.api.model.request.consult.JorfContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LastNElementRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetTableResponse;
import fr.gouv.lf.www.consult.jorf.dto.ContainerDTO;
import fr.gouv.lf.www.consult.jorf.dto.ContainerListDTO;
import fr.gouv.lf.www.consult.jorf.dto.JorfFactory;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.dto.TableDTO;
import fr.gouv.lf.www.consult.jorf.repository.JorfConsultRepository;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

@Service
public class JorfConsultServiceImpl implements JorfConsultService {

  @Autowired
  private JorfConsultRepository consultRepo;

  @Autowired
  private JorfFactory jorfFactory;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  @Override
  public JorfTextDTO displayJorfText(String textCid) {

      JorfConsultRequest request = new JorfConsultRequest(textCid);

      return jorfFactory.buildTextDTO(consultRepo.displayJorfText(request), externalUrl);
  }

  @Override
  public JorfTextDTO displayJorfText(String textCid, String searchedString) {

      JorfConsultRequest request = new JorfConsultRequest(textCid, searchedString);

      return jorfFactory.buildTextDTO(consultRepo.displayJorfText(request), externalUrl);
  }


  @Override
  public JorfTextDTO displayJorfTextById(JorfConsultRequest request) {
      ConsultJorfResponse engineText = consultRepo.displayJorfTextById(request);

      return jorfFactory.buildTextDTO(engineText, externalUrl);
  }

  @Override
  public ContainerListDTO displayJorfCont(Optional<String> year, Optional<String> month,
        Optional<String> day, Optional<String> num, Integer page, Integer pageSize) {
      GetJosResponse response = consultRepo.displayJorfCont(
            jorfFactory.buildJorfContRequest(year, month, day, num, page, pageSize));
      return jorfFactory.mapJosResponse(response, externalUrl);
  }

  @Override
  public ContainerListDTO displayJorfCont(String id, Integer page, Integer pageSize) {
      GetJosResponse response = consultRepo
            .displayJorfCont(jorfFactory.buildJorfContRequest(id, page, pageSize));
      return jorfFactory.mapJosResponse(response, externalUrl);
  }

  @Override
  public ContainerListDTO displayLastJorfCont(Integer nbToDisplay) {
      LastNElementRequest req = new LastNElementRequest();
      req.setNbElement(nbToDisplay);
      return jorfFactory.mapJorfCont(consultRepo.displayLastJorfCont(req), externalUrl);
  }

  @Override
  public ContainerListDTO displayJorfPeriod(DatePeriod period, Integer page, Integer pageSize) {
      GetJosResponse response = consultRepo
            .displayJorfCont(jorfFactory.buildJorfContRequest(period, page, pageSize));
      return jorfFactory.mapJosResponse(response, externalUrl);
  }

  @Override
  public Map<String, List<TableDTO>> displayTableForYear(Integer startYear, Integer endYear) {
      GetTableResponse response = consultRepo
            .displayTableForYear(jorfFactory.buildTableRequest(startYear, endYear));
      return jorfFactory.mapTableResponse(response);
  }

  @Override
  public String getDatesWithoutJo() {

      return consultRepo.getDatesWithoutJo();
  }

  @Override
  public List<String> getListYearWithTable() {

      List<String> lstYearWithoutTable = consultRepo.getYearsWithoutTable();
      List<String> lstYears = new ArrayList<>();

      // On construit les années des tables entre 1869 et 2015
      for (Integer i = 2015; i >= 1869; i--) {
        if (!lstYearWithoutTable.contains(i.toString())) {
            lstYears.add(i.toString());
        }
      }

      return lstYears;
  }

  @Override
  public JorfTextDTO getJoCidWithEliOrAlias(String textidEliOrAlias) {
    JorfConsultWithIdEliAliasRequest request = new JorfConsultWithIdEliAliasRequest(textidEliOrAlias);
    return jorfFactory.buildTextDTO(consultRepo.getJoCidWithEliOrAlias(request), externalUrl);
  }


  @Override
  public JorfTextDTO getJoByNor(String nor) {
    JorfConsultWithNorRequest request = new JorfConsultWithNorRequest(nor);
    return this.jorfFactory.buildTextDTO(this.consultRepo.getJoWithNor(request), this.externalUrl);
  }

  @Override
    public ContainerDTO getContainerById(String id) {
    ContainerListDTO listContDTO = new ContainerListDTO();
    listContDTO = this.displayJorfCont(id, 1, 1);
    if(listContDTO != null && listContDTO.getLstContainers().size() > 0) {
      List<ContainerDTO> listCont = listContDTO.getLstContainers();

      return listCont.get(0);
    }

    return null;
  }

  @Override
  public List<String> hasServicePublicLinksArticle(List<String> articleCid) {
      return consultRepo.hasServicePublicLinks(articleCid);
  }

  @Override
  public List<String> getCidArticlesChildsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids) {
      for (SubPartDTO elementCourant : lstSubParts) {
        if (isSubPartSection(elementCourant)) {
            SectionDTO sectionCourante = (SectionDTO) elementCourant;
            getCidArticlesChildsFromActiveNode(sectionCourante.getLstSubParts(), lstCids);
        }else {
            lstCids.add(elementCourant.getCid());
        }
      }
      return lstCids;
  }

  @Override
  public SectionDTO setComporteLiensServicePublic(SectionDTO elementCourant, List<String> response, boolean isFullMatchArticles) {
      if (isFullMatchArticles) {
        elementCourant.getLstSubParts().stream().filter(article -> (article instanceof ArticleDTO))
                .map(article -> (ArticleDTO) article).collect(Collectors.toList()).forEach((a) -> {
                    a.setComporteLiensSP(true);
                });

        elementCourant.getLstSubParts().stream().filter(section -> (section instanceof SectionDTO))
                .map(section -> (SectionDTO) section).collect(Collectors.toList()).forEach((s) -> {
                    if (s.getLstSubParts() != null) {
                      setComporteLiensServicePublic(s, response, true);
                    }
                });
      }else {
        for (SubPartDTO lstSubParts : elementCourant.getLstSubParts()) {
            if (isSubPartSection(lstSubParts)) {
              SectionDTO sectionCourante = (SectionDTO) lstSubParts;
              setComporteLiensServicePublic(sectionCourante, response, false);
            }else {
              ArticleDTO articleCourant = (ArticleDTO) lstSubParts;
              if(response.contains(articleCourant.getCid())) {
                  articleCourant.setComporteLiensSP(true);
              }
            }
        }
      }
      return elementCourant;
  }

  private boolean isSubPartSection(SubPartDTO subPart) {
      return ((subPart.getCid() != null) && ("SCTA".equals(subPart.getCid().substring(4, 8))));
  }
}
