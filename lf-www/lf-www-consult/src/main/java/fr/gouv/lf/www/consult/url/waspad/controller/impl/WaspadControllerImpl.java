package fr.gouv.lf.www.consult.url.waspad.controller.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;

import fr.gouv.lf.www.consult.cnil.service.CnilConsultService;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.juri.service.JuriConsultService;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.url.waspad.controller.WaspadController;

@Controller
public class WaspadControllerImpl implements WaspadController {

  private final static Logger LOGGER = LoggerFactory.getLogger(WaspadControllerImpl.class);

  @Autowired
  JorfConsultService jorfConsultService;

  @Autowired
  ConsultService codeConsultService;

  @Autowired
  JuriConsultService juriConsultService;

  @Autowired
  CnilConsultService cnilConsultService;

  @Override
  public JorfTextDTO getJoByNor(String nor) {
    LOGGER.debug("Recherche du JORF avec le nor {}.", nor);
    return this.jorfConsultService.getJoByNor(nor);
  }

  @Override
  public TextDTO getCodeByAncienId(String ancienId) {
    LOGGER.debug("Recherche du JORF avec l'ancien Id {}.", ancienId);
    return this.codeConsultService.getCodeByAncienId(ancienId);
  }

  @Override
  public fr.gouv.lf.www.consult.juri.dto.TextDTO getJuriByAncienId(String ancienId) {
    LOGGER.debug("Recherche dans les fonds de jurisprudence avec l'ancien Id {}.", ancienId);
    return this.juriConsultService.getJuriByAncienId(ancienId);
  }

  @Override
  public fr.gouv.lf.www.consult.cnil.dto.TextDTO getCnilByAncienId(String ancienId) {
    LOGGER.debug("Recherche dans le fond CNIL avec l'ancien Id {}.", ancienId);
    return this.cnilConsultService.getCnilByAncienId(ancienId);
  }

  @Override
  public ArticleDTO getArticleByIdAndNum(String Id,String num) {
    LOGGER.debug("Recherche du JORF avec l'ancien id et Numéro article {}.", Id, num);
    return this.codeConsultService.getArticleByIdAndNum(Id,num);
  }

}
