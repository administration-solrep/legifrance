package fr.gouv.lf.www.search.controller.lois;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.facet.LegiFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.base.TabSelected;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.util.SearchUtil;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchLodaAjaxControllerImpl extends AbstractSearchController implements SearchLodaAjaxController {

  @Override
  public JSONResult getLawResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);

    JSONResult result = new JSONResult();
    String htmlContent = null;
    String searchType = null;

    searchLawForm = new SearchLawForm(request, false);

    initSearch(searchLawForm, thymeleafContext, SearchTab.LAW);
    Map<String, String[]> facettes = new HashMap<>();

    ResultContainerDTO lstResults = null;

    if (searchLawForm.getPage() * searchLawForm.getPageSize() < 10000) {
      if (DATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        facettes.put(LawDecreeFacet.NATURE.getField(), searchLawForm.getSelectedFacetNature());
        facettes.put(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatArticle());

        lstResults = searchService.searchLawReleaseDate(searchLawForm, facettes);

        // Setter la valeur du nombre total de texte, lorsque des etats par nature sont selectionnés au prealable
        SearchUtil.countNbTextesByNature(searchLawForm.getSelectedFacetNature(), lstResults, LawDecreeFacet.NATURE.getField());
        searchLawForm.updateFacetNature(lstResults.getFacets().get(LawDecreeFacet.NATURE.getField()));
        searchType = LawDecreeFacet.NATURE.getField();

      } else if (STATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        facettes.put(LawDecreeFacet.TEXT_NATURE.getField(), searchLawForm.getSelectedFacetNature());

        facettes.put(LegiFacet.ARTICLE_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatArticle());
        facettes.put(LegiFacet.TEXT_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatTexte());

        lstResults = searchService.searchLawLegalStatus(searchLawForm, facettes);

        // Mise à jour des données avec le retour de la réponse
        searchLawForm.updateFacetNature(lstResults.getFacets().get(LawDecreeFacet.TEXT_NATURE.getField()));
        searchLawForm.updateFacetEtatArticle(lstResults.getFacets().get(LegiFacet.ARTICLE_LEGAL_STATUS.getField()));
        searchLawForm.updateFacetEtatTexte(lstResults.getFacets().get(LegiFacet.TEXT_LEGAL_STATUS.getField()));

        // Setter la valeur du nombre total d'articles, lorsque des etats sont selectionnés au prealable
        if (searchLawForm.getSelectedFacetEtatArticle().length > 0) {
          SearchUtil.countNbArticles(searchLawForm.getSelectedFacetEtatArticle(), lstResults, LegiFacet.ARTICLE_LEGAL_STATUS.getField());
        }
        searchType = LawDecreeFacet.TEXT_NATURE.getField();

      } else {
        throw new BusinessException(
          "Mauvais type de recherche : " + searchLawForm.getTypeRecherche());
      }

      boolean resultUnSeulLoda = lstResults.getTotalResultNumber() == 1 && lstResults.getTypePagination().equals(TypePagination.ARTICLE);
      String champ = request.getParameter("searchField");
      if (resultUnSeulLoda && (StringUtils.isBlank(champ) || (StringUtils.isNotBlank(champ) && !champ.equals("TITLE")))) {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalArticleNumber(), searchLawForm);
      } else {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchLawForm);
      }

      // Setter la valeur du nombre total de texte, lorsque des etats par nature sont selectionnés au prealable
      SearchUtil.countNbTextesByNature(searchLawForm.getSelectedFacetNature(), lstResults, searchType);

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable(LAW_RESULT_FACET_DATE_SIGNATURE, searchLawForm.getDateSignature());
      thymeleafContext.setVariable(LAW_RESULT_FACET_DATE_PUBLICATION, searchLawForm.getDatePublication());
      thymeleafContext.setVariable(LAW_RESULT_FACET_DATE_VERSION, searchLawForm.getDateVersion());
      thymeleafContext.setVariable("typePagination", lstResults.getTypePagination());
      thymeleafContext.setVariable("tooManyResult", false);
      thymeleafContext.setVariable("nbResultsArti", lstResults.getTotalArticleNumber());
      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchLawForm.setPage(0);
      searchLawForm.setPageSize(0);
      facettes.put(LawDecreeFacet.NATURE.getField(), searchLawForm.getSelectedFacetNature());
      facettes.put(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatArticle());
      if (DATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        lstResults = searchService.searchLawReleaseDate(searchLawForm, facettes);
        SearchUtil.countNbTextesByNature(searchLawForm.getSelectedFacetNature(), lstResults, LawDecreeFacet.NATURE.getField());
      } else if (STATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        lstResults = searchService.searchLawLegalStatus(searchLawForm, facettes);
        if (searchLawForm.getSelectedFacetEtatArticle().length > 0) {
          SearchUtil.countNbArticles(searchLawForm.getSelectedFacetEtatArticle(), lstResults, LegiFacet.ARTICLE_LEGAL_STATUS.getField());
        }
      }
      thymeleafContext.setVariable("nbResults", lstResults != null ? lstResults.getTotalResultNumber() : 0);
      thymeleafContext.setVariable("nbResultsArti", lstResults != null ? lstResults.getTotalArticleNumber() : 0);
      thymeleafContext.setVariable("typePagination", searchLawForm.getTypePagination());
      thymeleafContext.setVariable("tooManyResult", true);
    }
    thymeleafContext.setVariable(REQUETE, searchLawForm.getQuery());
    thymeleafContext.setVariable("id", "lois");
    thymeleafContext.setVariable("searchLawForm", searchLawForm);
    thymeleafContext.setVariable("tabForm", searchLawForm);
    thymeleafContext.setVariable("tabSelected", TabSelected.LAW);
    thymeleafContext.setVariable("searchField", request.getParameter("searchField"));

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContentLODA", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchLawForm(searchLawForm));

    return result;

  }

}
