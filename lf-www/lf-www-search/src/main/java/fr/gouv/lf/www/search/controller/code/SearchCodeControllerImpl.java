package fr.gouv.lf.www.search.controller.code;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.www.search.util.SearchUtil;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchCodeControllerImpl extends AbstractSearchController implements SearchCodeController {

  @RequestMapping(value = "/search/code", method = RequestMethod.GET)
  @Override
  public String getCodeResults(HttpServletRequest request, Model model) {

    resetMenu(model);

    Map<String, String[]> facettes = new HashMap<>();

    // XXX : Data validation
    String[] articleLegalStatus = DataValidationUtil.validateText(
      request.getParameterValues(CodeFacet.ARTICLE_LEGAL_STATUS.getName()), Action.TEXT);
    if (articleLegalStatus != null) {
      facettes.put(CodeFacet.ARTICLE_LEGAL_STATUS.getField(), articleLegalStatus);
    }
    // XXX : Data validation
    String[] textLegalStatus = DataValidationUtil.validateText(
      request.getParameterValues(CodeFacet.TEXT_LEGAL_STATUS.getName()), Action.TEXT);
    if (textLegalStatus != null) {
      facettes.put(CodeFacet.TEXT_LEGAL_STATUS.getField(), textLegalStatus);
    }

    searchCodeForm = new SearchCodeForm(request);

    initSearch(searchCodeForm, model, SearchTab.CODE, request);

    ResultContainerDTO lstResults = null;

    if (searchCodeForm.getPage() * searchCodeForm.getPageSize() < 10000) {
      if ("date".equals(searchCodeForm.getTypeRecherche())) {
        // XXX : Data validation
        String[] nomsCode = DataValidationUtil.validateText(
          request.getParameterValues(CodeFacet.NOM_CODE.getName()), Action.TEXT);
        if (nomsCode != null) {
          facettes.put(CodeFacet.NOM_CODE.getField(), nomsCode);
          facettes.put(CodeFacet.ARTICLE_LEGAL_STATUS.getField(), nomsCode);
        }
        lstResults = searchService.searchCodeReleaseDate(searchCodeForm, facettes);
        searchCodeForm
          .updateFacetCode(lstResults.getFacets().get(CodeFacet.NOM_CODE.getField()));
      } else if (STATE_SEARCH_TYPE.equals(searchCodeForm.getTypeRecherche())) {
        // XXX : Data validation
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

        // Setter la valeur du nombre total d'articles, lorsque des etats sont selectionnés au prealable
        if (articleLegalStatus.length > 0) {
          SearchUtil.countNbArticles(articleLegalStatus, lstResults, CodeFacet.ARTICLE_LEGAL_STATUS.getField());
        }
      } else {
        throw new BusinessException(
          "Mauvais type de recherche : " + searchLawForm.getTypeRecherche());
      }

      boolean resultUnSeulCode = (lstResults != null && lstResults.getTotalResultNumber() == 1 && lstResults.getTypePagination().equals(TypePagination.ARTICLE));
      String champ = request.getParameter("searchField");
      if (resultUnSeulCode && (StringUtils.isBlank(champ) || (StringUtils.isNotBlank(champ) && !champ.equals("TITLE")))) {
        PagerUtils.calculPage(model, lstResults.getTotalArticleNumber(), searchCodeForm);
      } else {
        PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchCodeForm);
      }
      model.addAttribute(SearchTab.CODE.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.CODE.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CODE.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CODE.getResultNumberVarArticleName(), lstResults.getTotalArticleNumber());

      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      model.addAttribute("pageInfo", null);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

      model.addAttribute("typePagination", lstResults.getTypePagination());
      model.addAttribute("typeRecherche", searchCodeForm.getTypeRecherche());
      model.addAttribute("searchField", request.getParameter("searchField"));
    } else {
      searchCodeForm.setPage(0);
      searchCodeForm.setPageSize(0);
      if ("date".equals(searchCodeForm.getTypeRecherche())) {
        lstResults = searchService.searchCodeReleaseDate(searchCodeForm, facettes);
      } else if (STATE_SEARCH_TYPE.equals(searchCodeForm.getTypeRecherche())) {
        lstResults = searchService.searchCodeLegalStatus(searchCodeForm, facettes);
      }
      model.addAttribute(SearchTab.CODE.getResultFilterVarName(),
        lstResults != null ? lstResults.getTotalResultNumber() : 0);
      model.addAttribute(SearchTab.CODE.getResultNumberVarName(),
        lstResults != null ? lstResults.getTotalResultNumber() : 0);
      model.addAttribute(SearchTab.CODE.getResultNumberVarArticleName(),
        lstResults != null ? lstResults.getTotalArticleNumber() : 0);
      model.addAttribute("typePagination", searchCodeForm.getTypePagination());
      model.addAttribute("searchField", request.getParameter("searchField"));
      model.addAttribute("tooManyResult", true);
    }
    model.addAttribute("tabForm", searchCodeForm);
    return RESULT_VIEW;

  }

}
