package fr.gouv.lf.www.consult.summary.service.impl;

import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.engine.api.model.request.consult.CodeConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LawDecreeConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LegiConsultRequest;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.summary.service.AbstractSummary;
import fr.gouv.lf.www.consult.summary.service.IBuildSummaryService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.WebContext;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * Service permettant de construire le sommaire pour les {@link TextDTO}.
 *
 * @author Sopra-Steria.
 */
@Service
public class BuildSummaryServiceTextDTOImpl extends AbstractSummary implements IBuildSummaryService<TextDTO> {

  private static final Logger logger = LoggerFactory.getLogger(BuildSummaryServiceTextDTOImpl.class);

  private static final String FRAGMENT_SOMMAIRE_CODE = "fragments/sommaireCode";
  private static final String FRAGMENT_SOMMAIRE_LODA = "fragments/sommaireLoda";
  private static final String FRAGMENT_SOMMAIRE_LODA_ARTICLE = "fragments/sommaireLodaArticle";

  @Autowired
  ITemplateEngine templateEngine;
  @Autowired
  ConsultService consultService;

  @Override
  public TextDTO getDTO(Map<String, String[]> params) {
    SummaryFund summaryFund = super.getSummaryFund(params);
    logger.debug("Fonds d'origine : {}", summaryFund);
    if(summaryFund != null) {
      switch (summaryFund) {
      case SECTION_CODE:
        TextDTO td = this.consultService.displayCode(buildCodeConsultRequest(params));
        this.consultService.getActiveSectionFromCodesAndMarqueNoeudsChemin(td);
        return td;
      case LODA_TEXT:
        return this.consultService.displayLawDecree(buildLawDecreeConsultRequest(params));
      case ARTICLE_PAGE_CODE:
        /* [ALM-590][MANTIS-12771] L'affichage du sommaire d'un article fonctionne désormais comme pour une section,
         * sans perte d'information => les sections vides/sans article seront aussi affichées. */
        TextDTO tdArticle = this.consultService.displayCode(buildCodeConsultRequest(params));
        try {
          ArticleDTO article = tdArticle.getArticleById((super.getParamValueFromRequest(params, "articleId")));
          if (tdArticle.getSectionContainingArticle(article.getId()).isPresent()) {
            tdArticle.getSectionContainingArticle(article.getId()).get().setCurrentlySelected(Boolean.TRUE);
          }
          tdArticle.setNoeudCheminSommaireDownToArticle(article.getId());
        }catch (Exception e){
          try {
            Date dateCode = null;
            String articleId = super.getParamValueFromRequest(params, "articleId");
            String dateCodeStr = super.getParamValueFromRequest(params, REF_REQUEST_DATECODE);
            if (StringUtils.isNotEmpty(dateCodeStr)) {
              dateCode = DataValidationUtil.validateDate(dateCodeStr, null, Action.DATE_ISO, "date de version");
            }
            Article article = consultService.getArticleDetail(articleId);
            ArticleVersion articleVersion = LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), dateCode, article.getId());
            try {
              ArticleDTO articleDto = tdArticle.getArticleById(articleVersion.getId());
              if (tdArticle.getSectionContainingArticle(articleDto.getId()).isPresent()) {
                tdArticle.getSectionContainingArticle(articleDto.getId()).get().setCurrentlySelected(Boolean.TRUE);
              }
              tdArticle.setNoeudCheminSommaireDownToArticle(articleDto.getId());
            }catch(Exception z){
              LegiConsultRequest legirequest = buildLegiConsultRequest(params);
              legirequest.setTextId(article.getCid());
              tdArticle = this.consultService.displayTextById(legirequest);
              this.consultService.getSectionByCidElement(tdArticle, article.getCid());
            }
          }catch(Exception er){
            String id = super.getParamValueFromRequest(params, "articleId");
            CodeConsultRequest legiRequest = buildCodeConsultRequest(params);
            legiRequest.setSctCid(id);
            tdArticle = this.consultService.displayCode(legiRequest);
            this.consultService.getSectionByCidElement(tdArticle, id);
            this.consultService.getSectionByIdElement(tdArticle, id);
          }
        }
        this.consultService.getActiveSectionFromCodesAndMarqueNoeudsChemin(tdArticle);
        return tdArticle;
      case ARTICLE_PAGE_LODA:
        TextDTO lodaText = this.consultService.displayTextById(buildLegiConsultRequest(params));
        ArticleDTO singleArticle = lodaText.getArticleById((super.getParamValueFromRequest(params, REF_REQUEST_TEXTID)));
        if(lodaText.getSectionContainingArticle(singleArticle.getId()).isPresent()) {
            lodaText.getSectionContainingArticle(singleArticle.getId()).get().setCurrentlySelected(Boolean.TRUE);
          }
        lodaText.setNoeudCheminSommaireDownToArticle(singleArticle.getId());
        return lodaText;
      default:
        break;
      }
    } else {
      logger.error("Le fond d'origine n'est pas définit.");
    }
    return null;
  }


  @Override
  public String generateHtmlContent(WebContext thymeleafContext, TextDTO dto, Map<String, String[]> params) {
    logger.debug("Génération de l'HTML correspondant au sommaire du code ou texte consolidé.");
    return this.templateEngine.process(getFragment(params), getThymeleafContext(dto, thymeleafContext, params));
  }

  @Override
  public WebContext getThymeleafContext(TextDTO dto, WebContext thymeleafContext, Map<String, String[]> params) {
    logger.debug("Alimentation du contexte Thymeleaf avec le DTO pour le sommaire du code / texte consolidé.");
    SummaryFund summaryFund = super.getSummaryFund(params);
    boolean isCurrentDate = Boolean.parseBoolean(super.getParamValueFromRequest(params, "isCurrentDate"));
    Date dateDocument = computeDateFromString(super.getParamValueFromRequest(params, REF_REQUEST_DATECODE));
    if(summaryFund != null) {
      switch (summaryFund) {
      case SECTION_CODE:
      case ARTICLE_PAGE_CODE:
        this.consultService.getActiveSectionFromCodesAndMarqueNoeudsChemin(dto);
        thymeleafContext.setVariable("sommaireCode", dto);
        thymeleafContext.setVariable("isSommaireCorrect", true);
        break;
      case LODA_TEXT:
      case ARTICLE_PAGE_LODA:
        thymeleafContext.setVariable("sommaireLodaText", dto);
        break;
      default:
        break;
      }
      thymeleafContext.setVariable("dateConsult", dateDocument);
      thymeleafContext.setVariable("formattedConsultDate", new SimpleDateFormat("yyyy-MM-dd").format(dateDocument));
      thymeleafContext.setVariable("isCurrentDate", isCurrentDate);
    }
    return thymeleafContext;
  }

  @Override
  public String getFragment(Map<String, String[]> params) {
    String fragment = StringUtils.EMPTY;
    SummaryFund summaryFund = super.getSummaryFund(params);
    if (summaryFund != null) {
      switch (summaryFund) {
        case SECTION_CODE:
      case ARTICLE_PAGE_CODE:
        fragment = FRAGMENT_SOMMAIRE_CODE;
        break;
      case LODA_TEXT:
        fragment = FRAGMENT_SOMMAIRE_LODA;
        break;
      case ARTICLE_PAGE_LODA:
        fragment = FRAGMENT_SOMMAIRE_LODA_ARTICLE;
        break;
      default:
        break;
      }
    }
    logger.debug("Récupération du fragment {}", fragment);
    return fragment;
  }

  @Override
  public void updateJSONResult(JSONResult jsonResult, TextDTO dto, String htmlContent) {
    logger.debug("Mise à jour du JSONResult avec le KaliContDTO extrait et le contenu HTML.");
    super.computeDefaultJsonResult(jsonResult, dto, htmlContent);
  }

  private Date computeDateFromString(String dateStr) {
    Date computedDate = null;
    if(StringUtils.isNotEmpty(dateStr)) {
      computedDate = DataValidationUtil.validateDate(dateStr, null, Action.DATE_ISO, "date de version");
    }
    return computedDate;
  }

  private CodeConsultRequest buildCodeConsultRequest(Map<String, String[]> params) {
    Date dateCode = null;
    String textId = super.getParamValueFromRequest(params, REF_REQUEST_TEXTID);
    String dateCodeStr = super.getParamValueFromRequest(params, REF_REQUEST_DATECODE);
    if (StringUtils.isNotEmpty(dateCodeStr)) {
      dateCode = DataValidationUtil.validateDate(dateCodeStr, null, Action.DATE_ISO, "date de version");
    }
    String sectionId = super.getParamValueFromRequest(params, REF_REQUEST_SCTCID);
    String searchedString = super.getParamValueFromRequest(params, REF_REQUEST_SEARCHED_STRING);
    boolean isAbrogated = Boolean.parseBoolean(super.getParamValueFromRequest(params, REF_REQUEST_IS_ABROGATED));
    logger.debug(
        "Récupération du TextDTO pour le code avec textId:{}, sectionId:{}, dateCode:{}, searchedString:{}, isAbrogated:{}",
        textId, sectionId, dateCode, searchedString, isAbrogated);
    CodeConsultRequest request = StringUtils.isEmpty(searchedString) ? new CodeConsultRequest(textId, dateCode, sectionId)
        : new CodeConsultRequest(textId, dateCode, sectionId, searchedString);
    request.setAbrogated(isAbrogated);
    return request;
  }

  private LawDecreeConsultRequest buildLawDecreeConsultRequest(Map<String, String[]> params) {
    Date dateCode = null;
    String textId = super.getParamValueFromRequest(params, REF_REQUEST_TEXTID);
    String dateCodeStr = super.getParamValueFromRequest(params, REF_REQUEST_DATECODE);
    if (StringUtils.isNotEmpty(dateCodeStr)) {
      dateCode = DataValidationUtil.validateDate(dateCodeStr, null, Action.DATE_ISO, "date de version");
    }
    String searchedString = super.getParamValueFromRequest(params, REF_REQUEST_SEARCHED_STRING);
    logger.debug("Récupération du TextDTO pour le LODA avec textId:{}, dateCode:{}, searchedString:{}", textId, dateCode, searchedString);
    return StringUtils.isEmpty(searchedString) ? new LawDecreeConsultRequest(textId, dateCode)
        : new LawDecreeConsultRequest(textId, dateCode, searchedString);
  }

  private LegiConsultRequest buildLegiConsultRequest(Map<String, String[]> params) {
    Date dateCode = null;
    String textId = super.getParamValueFromRequest(params, REF_REQUEST_TEXTID);
    String dateCodeStr = super.getParamValueFromRequest(params, REF_REQUEST_DATECODE);
    if (StringUtils.isNotEmpty(dateCodeStr)) {
      dateCode = DataValidationUtil.validateDate(dateCodeStr, null, Action.DATE_ISO, "date de version");
    }
    logger.debug(
        "Récupération du TextDTO pour le code avec textId:{}, dateCode:{}", textId, dateCode);
    return new LegiConsultRequest(textId, dateCode);
  }

}
