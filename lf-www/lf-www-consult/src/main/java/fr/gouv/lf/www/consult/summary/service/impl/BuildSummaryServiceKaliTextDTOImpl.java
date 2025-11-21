package fr.gouv.lf.www.consult.summary.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import fr.gouv.lf.www.consult.kali.dto.KaliArticleDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliSectionDTO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.engine.api.model.request.consult.KaliContConsultRequest;
import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.kali.service.KaliConsultService;
import fr.gouv.lf.www.consult.summary.service.AbstractSummary;
import fr.gouv.lf.www.consult.summary.service.IBuildSummaryService;

/**
 * Service permettant de construire le sommaire pour les {@link KaliTextDTO}.
 *
 * @author Sopra-Steria.
 */
@Service
public class BuildSummaryServiceKaliTextDTOImpl extends AbstractSummary implements IBuildSummaryService<KaliContDTO> {

  private static final Logger logger = LoggerFactory.getLogger(BuildSummaryServiceKaliTextDTOImpl.class);
  private static final String FRAGMENT_SOMMAIRE_KALI_TEXT = "fragments/sommaireKaliText";

  @Autowired
  ITemplateEngine templateEngine;
  @Autowired
  KaliConsultService kaliConsultService;

  @Override
  public KaliContDTO getDTO(Map<String, String[]> params) {
    logger.debug("Calcul du KaliContDTO à partir des paramètres suivants : {}", params);
    KaliContDTO kaliContDto = this.kaliConsultService.displayConteneur(buildKaliContConsultRequest(params));
    sortSectionArticleById(kaliContDto.getSections());
    if(kaliContDto != null) {
      // Marquage de l'ensemble des elements du noeud pour affichage correct dans le sommaire.
      this.kaliConsultService.getSectionFromKaliAndMarqueNoeuds(kaliContDto, super.getParamValueFromRequest(params, REF_REQUEST_ID),
          Boolean.valueOf(super.getParamValueFromRequest(params, REF_REQUEST_IS_ABROGATED)), super.getParamValueFromRequest(params, REF_REQUEST_NUM_RENVOI));
    }
    return kaliContDto;
  }

  @Override
  public String generateHtmlContent(WebContext thymeleafContext, KaliContDTO dto, Map<String, String[]> params) {
    logger.debug("Génération de l'HTML correspondant au sommaire du KaliText.");
    return this.templateEngine.process(getFragment(params), getThymeleafContext(dto, thymeleafContext, params));
  }

  @Override
  public WebContext getThymeleafContext(KaliContDTO dto, WebContext thymeleafContext, Map<String, String[]> params) {
    logger.debug("Alimentation du contexte Thymeleaf avec le DTO pour le sommaire du KaliText.");
    String containerId = super.getParamValueFromRequest(params, REF_REQUEST_ID_CONTAINER);
    if(StringUtils.isNotEmpty(containerId)) {
      thymeleafContext.setVariable("idConteneur", containerId);
    }
    thymeleafContext.setVariable("sommaireKaliText", dto);
    return thymeleafContext;
  }

  @Override
  public String getFragment(Map<String, String[]> params) {
    logger.debug("Récupération du fragment {}", FRAGMENT_SOMMAIRE_KALI_TEXT);
    return FRAGMENT_SOMMAIRE_KALI_TEXT;
  }

  @Override
  public void updateJSONResult(JSONResult jsonResult, KaliContDTO dto, String htmlContent) {
    logger.debug("Mise à jour du JSONResult avec le KaliContDTO extrait et le contenu HTML.");
    if(StringUtils.isNotEmpty(dto.getTitre())) {
      jsonResult.setTitle(dto.getTitre());
    }
    jsonResult.setContent(htmlContent);
  }

  private KaliContConsultRequest buildKaliContConsultRequest(Map<String, String[]> params) {
    String idContainer = super.getParamValueFromRequest(params, REF_REQUEST_ID_CONTAINER);
    String searchedString = super.getParamValueFromRequest(params, REF_REQUEST_SEARCHED_STRING);
    logger.debug("Recherche du KaliTextDTO complet avec l'idConteneur {} et la chaîne recherchée : [{}]", idContainer, searchedString);
    return StringUtils.isNotBlank(searchedString) ? new KaliContConsultRequest(idContainer, searchedString)
        : new KaliContConsultRequest(idContainer);
  }

  private void sortSectionArticleById(List<KaliSectionDTO> kaliSections){
    try {
      if (kaliSections != null) {
        for(KaliSectionDTO kaliSection: kaliSections){
          if(!kaliSection.getArticles().isEmpty()){
            kaliSection.getArticles().sort(Comparator.comparing(KaliArticleDTO::getId));
          }
          if(!kaliSection.getSections().isEmpty()){
            sortSectionArticleById(kaliSection.getSections());
          }
        }
      }
    }catch(Exception e){}
  }

}
