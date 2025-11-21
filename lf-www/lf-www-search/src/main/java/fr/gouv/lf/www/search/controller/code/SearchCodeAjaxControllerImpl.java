package fr.gouv.lf.www.search.controller.code;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.www.search.util.SearchUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchCodeAjaxControllerImpl extends AbstractSearchController implements SearchCodeAjaxController {

  @Override
  public JSONResult getCodeResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();
    Map<String, String[]> facettes = new HashMap<>();

    // XXX : Data Validation
    String[] articleLegalStatus = DataValidationUtil.validateText(
      request.getParameterValues(CodeFacet.ARTICLE_LEGAL_STATUS.getName()), Action.TEXT);
    if (articleLegalStatus != null) {
      facettes.put(CodeFacet.ARTICLE_LEGAL_STATUS.getField(), articleLegalStatus);
    }

    // XXX : Data Validation
    String[] textLegalStatus = DataValidationUtil.validateText(
      request.getParameterValues(CodeFacet.TEXT_LEGAL_STATUS.getName()), Action.TEXT);
    if (textLegalStatus != null) {
      facettes.put(CodeFacet.TEXT_LEGAL_STATUS.getField(), textLegalStatus);
    }

    searchCodeForm = new SearchCodeForm(request);

    initSearch(searchCodeForm, thymeleafContext, SearchTab.CODE);

    ResultContainerDTO lstResults = null;
    String htmlContent = null;

    if (searchCodeForm.getPage() * searchCodeForm.getPageSize() < 10000) {
      if ("date".equals(searchCodeForm.getTypeRecherche())) {
        // XXX : Data Validation
        String[] nomsCode = DataValidationUtil.validateText(
          request.getParameterValues(CodeFacet.NOM_CODE.getName()), Action.TEXT);
        if (nomsCode != null) {
          facettes.put(CodeFacet.NOM_CODE.getField(), nomsCode);
        }
        lstResults = searchService.searchCodeReleaseDate(searchCodeForm, facettes);
        searchCodeForm
          .updateFacetCode(lstResults.getFacets().get(CodeFacet.NOM_CODE.getField()));
        searchCodeForm.setTypePagination(lstResults.getTypePagination());
      } else if (STATE_SEARCH_TYPE.equals(searchCodeForm.getTypeRecherche())) {
        // XXX : Data Validation
        String[] textNomsCode = DataValidationUtil.validateText(
          request.getParameterValues(CodeFacet.TEXT_NOM_CODE.getName()), Action.TEXT);
        if (textNomsCode != null) {
          facettes.put(CodeFacet.TEXT_NOM_CODE.getField(), textNomsCode);
        }
        lstResults = searchService.searchCodeLegalStatus(searchCodeForm, facettes);
        searchCodeForm
          .updateFacetCode(lstResults.getFacets().get(CodeFacet.TEXT_NOM_CODE.getField()));
        searchCodeForm.updateFacetEtatArticle(
          lstResults.getFacets().get(CodeFacet.ARTICLE_LEGAL_STATUS.getField()));
        searchCodeForm.updateFacetEtatTexte(

          lstResults.getFacets().get(CodeFacet.TEXT_LEGAL_STATUS.getField()));
        searchCodeForm.setTypePagination(lstResults.getTypePagination());

        // Setter la valeur du nombre total d'articles, lorsque des etats sont selectionnés au prealable
        if (articleLegalStatus.length > 0) {
          SearchUtil.countNbArticles(articleLegalStatus, lstResults, CodeFacet.ARTICLE_LEGAL_STATUS.getField());
        }
      } else {
        throw new BusinessException(
          "Mauvais type de recherche : " + searchCodeForm.getTypeRecherche());
      }

      boolean resultUnSeulCode = (lstResults != null && lstResults.getTotalResultNumber() == 1 && lstResults.getTypePagination().equals(TypePagination.ARTICLE));
      String champ = request.getParameter("searchField");
      if (resultUnSeulCode && (StringUtils.isBlank(champ) || (StringUtils.isNotBlank(champ) && !champ.equals("TITLE")))) {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalArticleNumber(), searchCodeForm);
      } else {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchCodeForm);
      }
      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("typePagination", lstResults.getTypePagination());
      thymeleafContext.setVariable("tooManyResult", false);
      thymeleafContext.setVariable("nbResultsArti", lstResults.getTotalArticleNumber());
      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchCodeForm.setPage(0);
      searchCodeForm.setPageSize(0);
      if ("date".equals(searchCodeForm.getTypeRecherche())) {
        lstResults = searchService.searchCodeReleaseDate(searchCodeForm, facettes);
      } else if (STATE_SEARCH_TYPE.equals(searchCodeForm.getTypeRecherche())) {
        lstResults = searchService.searchCodeLegalStatus(searchCodeForm, facettes);
      }
      thymeleafContext.setVariable("nbResults", lstResults != null ? lstResults.getTotalResultNumber() : 0);
      thymeleafContext.setVariable("nbResultsArti", lstResults != null ? lstResults.getTotalArticleNumber() : 0);
      thymeleafContext.setVariable("typePagination", searchCodeForm.getTypePagination());
      thymeleafContext.setVariable("tooManyResult", true);
    }
    thymeleafContext.setVariable("searchField", request.getParameter("searchField"));
    thymeleafContext.setVariable("id", "code");
    thymeleafContext.setVariable(REQUETE, searchCodeForm.getQuery());
    thymeleafContext.setVariable("searchCodeForm", searchCodeForm);
    thymeleafContext.setVariable("tabForm", searchCodeForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContentCode", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchCodeForm(searchCodeForm));

    return result;
  }

}
