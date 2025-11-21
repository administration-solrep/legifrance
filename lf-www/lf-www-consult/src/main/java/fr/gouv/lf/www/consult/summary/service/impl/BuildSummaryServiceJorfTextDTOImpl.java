package fr.gouv.lf.www.consult.summary.service.impl;

import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.summary.service.AbstractSummary;
import fr.gouv.lf.www.consult.summary.service.IBuildSummaryService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.WebContext;

import java.util.Map;

/**
 * Service permettant de construire le sommaire pour les {@link JorfTextDTO}.
 *
 * @author Sopra-Steria.
 */
@Service
public class BuildSummaryServiceJorfTextDTOImpl extends AbstractSummary implements IBuildSummaryService<JorfTextDTO> {

  private static final Logger logger = LoggerFactory.getLogger(BuildSummaryServiceJorfTextDTOImpl.class);
  private static final String FRAGMENT_SOMMAIRE_JORF_TEXT = "fragments/sommaireJorfText";
  private static final String FRAGMENT_SOMMAIRE_JORF_ARTI = "fragments/sommaireJorfArticle";

  @Autowired
  ITemplateEngine templateEngine;
  @Autowired
  JorfConsultService jorfConsultService;

  @Override
  public JorfTextDTO getDTO(Map<String, String[]> params) {
    String textCid = super.getParamValueFromRequest(params, REF_REQUEST_TEXTCID);
    String cidJorfTextDTO = super.getParamValueFromRequest(params, REF_REQUEST_CID);

    SummaryFund summaryFund = super.getSummaryFund(params);
    logger.debug("Fonds d'origine : {}", summaryFund);
    if(summaryFund != null) {
      switch (summaryFund) {
      case JORF_TEXT:
        String targetId = (textCid.startsWith("JORFARTI") || textCid.startsWith("JORFSCTA")) ? cidJorfTextDTO : textCid;
        String searchedString = super.getParamValueFromRequest(params, REF_REQUEST_SEARCHED_STRING);
        logger.debug("Recherche du DTO complet avec le cid {} et la chaîne recherchée : {}", targetId, searchedString);
        return StringUtils.isNotBlank(searchedString) ? this.jorfConsultService.displayJorfText(targetId, searchedString)
            : this.jorfConsultService.displayJorfText(targetId);
      case ARTICLE_PAGE_JORF:
        JorfTextDTO jorfText = jorfConsultService.displayJorfTextById(new JorfConsultRequest(textCid));
        ArticleDTO article = jorfText.getArticleById(textCid);
        if(jorfText.getSectionContainingArticle(article.getId()).isPresent()) {
                jorfText.getSectionContainingArticle(article.getId()).get().setCurrentlySelected(Boolean.TRUE);
            }
              jorfText.setNoeudCheminSommaireDownToArticle(article.getId());
        return jorfText;
      default:
        break;
      }
    } else {
      logger.error("Le fond d'origine n'est pas définit.");
    }
    return null;
  }

  @Override
  public String generateHtmlContent(WebContext thymeleafContext, JorfTextDTO dto, Map<String, String[]> params) {
    logger.debug("Génération de l'HTML correspondant au sommaire du JorfText.");
    return this.templateEngine.process(getFragment(params), getThymeleafContext(dto, thymeleafContext, params));
  }

  @Override
  public WebContext getThymeleafContext(JorfTextDTO dto, WebContext thymeleafContext, Map<String, String[]> params) {
    logger.debug("Alimentation du contexte Thymeleaf avec le DTO pour le sommaire du JorfText.");
    if(dto != null) {
      thymeleafContext.setVariable("sommaireJorfText", dto);
    }
    return thymeleafContext;
  }

  @Override
  public String getFragment(Map<String, String[]> params) {
    String fragment = StringUtils.EMPTY;
    SummaryFund summaryFund = super.getSummaryFund(params);
    if (summaryFund != null) {
      switch (summaryFund) {
        case JORF_TEXT:
        fragment = FRAGMENT_SOMMAIRE_JORF_TEXT;
        break;
      case ARTICLE_PAGE_JORF:
        fragment = FRAGMENT_SOMMAIRE_JORF_ARTI;
        break;
      default:
        break;
      }
    }
    logger.debug("Récupération du fragment {}", fragment);
    return fragment;
  }

  @Override
  public void updateJSONResult(JSONResult jsonResult, JorfTextDTO dto, String htmlContent) {
    logger.debug("Mise à jour du JSONResult avec le JorfTextDTO extrait et le contenu HTML.");
    super.computeDefaultJsonResult(jsonResult, dto, htmlContent);
  }

}
