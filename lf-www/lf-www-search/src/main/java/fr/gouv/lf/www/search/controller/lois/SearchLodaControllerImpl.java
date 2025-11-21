package fr.gouv.lf.www.search.controller.lois;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.facet.LegiFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.util.SearchUtil;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchLodaControllerImpl extends AbstractSearchController implements SearchLodaController {

  @RequestMapping(value = "/search/lois", method = RequestMethod.GET)
  @Override
  public String getLawResults(HttpServletRequest request, Model model) throws ParseException {
    resetMenu(model);
    searchLawForm = new SearchLawForm(request, false);
    initSearch(searchLawForm, model, SearchTab.LAW, request);
    Map<String, String[]> facettes = new HashMap<>();
    String searchType = null;

    ResultContainerDTO lstResults = null;

    if (searchLawForm.getPage() * searchLawForm.getPageSize() < 10000) {
      if (DATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        facettes.put(LawDecreeFacet.NATURE.getField(), searchLawForm.getSelectedFacetNature());
        facettes.put(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatArticle());

        lstResults = searchService.searchLawReleaseDate(searchLawForm, facettes);
        searchLawForm.updateFacetNature(lstResults.getFacets().get(LawDecreeFacet.NATURE.getField()));
        searchType = LawDecreeFacet.NATURE.getField();
      } else if (STATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        facettes.put(LawDecreeFacet.TEXT_NATURE.getField(), searchLawForm.getSelectedFacetNature());
        facettes.put(LegiFacet.ARTICLE_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatArticle());
        facettes.put(LegiFacet.TEXT_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatTexte());

        lstResults = searchService.searchLawLegalStatus(searchLawForm, facettes);

        // Mise à jour des données avec le retour de la réponse
        searchLawForm.updateFacetEtatArticle(lstResults.getFacets().get(LegiFacet.ARTICLE_LEGAL_STATUS.getField()));
        searchLawForm.updateFacetEtatTexte(lstResults.getFacets().get(LegiFacet.TEXT_LEGAL_STATUS.getField()));
        searchLawForm.updateFacetNature(lstResults.getFacets().get(LawDecreeFacet.TEXT_NATURE.getField()));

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
        PagerUtils.calculPage(model, lstResults.getTotalArticleNumber(), searchLawForm);
      } else {
        PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchLawForm);
      }

      // Setter la valeur du nombre total de texte, lorsque des etats par nature sont selectionnés au prealable
      SearchUtil.countNbTextesByNature(searchLawForm.getSelectedFacetNature(), lstResults, searchType);

      model.addAttribute(LAW_RESULT_FACET_DATE_SIGNATURE, searchLawForm.getDateSignature());
      model.addAttribute(LAW_RESULT_FACET_DATE_PUBLICATION, searchLawForm.getDatePublication());
      model.addAttribute(LAW_RESULT_FACET_DATE_VERSION, searchLawForm.getDateVersion());
      model.addAttribute(SearchTab.LAW.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.LAW.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.LAW.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("typePagination", lstResults.getTypePagination());
      model.addAttribute("tooManyResult", false);
      model.addAttribute(SearchTab.LAW.getResultNumberVarArticleName(), lstResults.getTotalArticleNumber());


      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      model.addAttribute("pageInfo", null);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchLawForm.setPage(0);
      searchLawForm.setPageSize(0);
      facettes.put(LawDecreeFacet.NATURE.getField(), searchLawForm.getSelectedFacetNature());
      facettes.put(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatArticle());
      if (DATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        lstResults = searchService.searchLawReleaseDate(searchLawForm, facettes);
      } else if (STATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        lstResults = searchService.searchLawLegalStatus(searchLawForm, facettes);
        if (searchLawForm.getSelectedFacetEtatArticle().length > 0) {
          SearchUtil.countNbArticles(searchLawForm.getSelectedFacetEtatArticle(), lstResults, LegiFacet.ARTICLE_LEGAL_STATUS.getField());
        }
      }
      model.addAttribute(SearchTab.LAW.getResultFilterVarName(),
        lstResults != null ? lstResults.getTotalResultNumber() : 0);
      model.addAttribute(SearchTab.LAW.getResultNumberVarName(),
        lstResults != null ? lstResults.getTotalResultNumber() : 0);
      model.addAttribute(SearchTab.LAW.getResultNumberVarArticleName(),
        lstResults != null ? lstResults.getTotalArticleNumber() : 0);
      model.addAttribute("typePagination", searchLawForm.getTypePagination());
      model.addAttribute("tooManyResult", true);
    }
    model.addAttribute("searchField", request.getParameter("searchField"));
    model.addAttribute("tabForm", searchLawForm);
    model.addAttribute(REQUETE, searchLawForm.getQuery());

    return RESULT_VIEW;
  }
}
