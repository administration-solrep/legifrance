package fr.gouv.lf.www.search.controller.kali;

import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchKaliForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.ResultDTO;
import fr.gouv.lf.www.search.util.SearchUtil;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@SessionScope
public class SearchKaliControllerImpl extends AbstractSearchController implements SearchKaliController {

  @RequestMapping(value = "/search/kali", method = RequestMethod.GET)
  @Override
  public String getKaliResults(HttpServletRequest request, Model model) {
    resetMenu(model);
    SearchKaliForm tabForm = new SearchKaliForm(request);
    initSearch(tabForm, model, SearchTab.KALI, request);
    Map<String, String[]> facettes = new LinkedHashMap<>();
    facettes.put(KaliFacet.ACTIVITE.getName(), tabForm.getSelectedFacetteActivite());
    facettes.put(KaliFacet.ARTICLE_LEGAL_STATUS.getName(), tabForm.getSelectedFacetteEtatArticles());
    facettes.put(KaliFacet.LEGAL_STATUS.getName(), tabForm.getSelectedFacetteEtat());
    facettes.put(KaliFacet.ARTICLE_QUESTION_USUELLE.getName(), tabForm.getSelectedFacetteQuestUsuelle());
    facettes.put(KaliFacet.NATURE_TEXTE_CITE.getName(), tabForm.getSelectedFacetteNatureTexteCite());
    facettes.put(KaliFacet.NOM_CODE_CITE.getName(), tabForm.getSelectedFacetteNomCodeCite());
    facettes.put(KaliFacet.TEXTE_BASE.getName(), tabForm.getSelectedFacetteTexteBase());
    ResultContainerDTO lstResults = null;

    if (tabForm.getPage() * tabForm.getPageSize() < 10000) {
      lstResults = searchService.searchBranchAgreemt(tabForm, facettes);

      tabForm.updateFacetActivite(lstResults.getFacets().get(KaliFacet.ACTIVITE.getName()));
      tabForm.updateFacetEtatArticle(lstResults.getFacets().get(KaliFacet.ARTICLE_LEGAL_STATUS.getName()));
      tabForm.updateFacetEtat(lstResults.getFacets().get(KaliFacet.LEGAL_STATUS.getName()));
      tabForm.updateFacetQuestUsuelle(lstResults.getFacets().get(KaliFacet.ARTICLE_QUESTION_USUELLE.getName()));
      tabForm.updateFacetNomCodeCite(lstResults.getFacets().get(KaliFacet.NOM_CODE_CITE.getName()));

      tabForm.updateFacetTexteBase(lstResults.getFacets().get(KaliFacet.TEXTE_BASE.getName()));

      // Setter la valeur du nombre total d'articles, lorsque des etats sont selectionnés au prealable
      if (tabForm.getSelectedFacetteEtatArticles().length > 0) {
        SearchUtil.countNbArticles(tabForm.getSelectedFacetteEtatArticles(), lstResults, KaliFacet.ARTICLE_LEGAL_STATUS.getName());
      }

      if (StringUtils.isNotBlank(tabForm.getIdKaliCont()) && CollectionUtils.isNotEmpty(lstResults.getResults())) {
        if (lstResults.getResults().size() > 1) {
          for (ResultDTO r : lstResults.getResults()) {
            if (r.getTitles().getFirst().getTitle().contains("Convention collective")) {
              tabForm.addAdvancedKaliCont(
                r.getTitles().getFirst().getTitle(), tabForm.getIdKaliCont());
            }
          }
        } else {
          tabForm.addAdvancedKaliCont(
            lstResults.getResults().getFirst().getTitles().getFirst().getTitle(),
            tabForm.getIdKaliCont());
        }
      }

      boolean resultUnSeulKali = lstResults.getTotalResultNumber() == 1 && lstResults.getTypePagination().equals(TypePagination.ARTICLE);
      String champ = request.getParameter("searchField");
      if (resultUnSeulKali && (StringUtils.isBlank(champ) || (StringUtils.isNotBlank(champ) && !champ.equals("TITLE")))) {
        PagerUtils.calculPage(model, lstResults.getTotalArticleNumber(), tabForm);
      } else {
        PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), tabForm);
      }

      // Setter la valeur du nombre total de texte, lorsque des etats par nature sont selectionnés au prealable
      SearchUtil.countNbTextesByEtatJuridique(tabForm.getSelectedFacetteEtat(), lstResults, KaliFacet.LEGAL_STATUS.getName());

      model.addAttribute(SearchTab.KALI.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.KALI.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.KALI.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("typePagination", lstResults.getTypePagination());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      model.addAttribute("pageInfo", null);
      model.addAttribute(SearchTab.KALI.getResultNumberVarArticleName(), lstResults.getTotalArticleNumber());

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchKaliForm.setPage(0);
      searchKaliForm.setPageSize(0);
      lstResults = searchService.searchBranchAgreemt(searchKaliForm, facettes);
      if (tabForm.getSelectedFacetteEtatArticles().length > 0) {
        SearchUtil.countNbArticles(tabForm.getSelectedFacetteEtatArticles(), lstResults, KaliFacet.ARTICLE_LEGAL_STATUS.getName());
      }
      model.addAttribute(SearchTab.KALI.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.KALI.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.KALI.getResultNumberVarArticleName(), lstResults.getTotalArticleNumber());
      model.addAttribute("typePagination", tabForm.getTypePagination());
      model.addAttribute("tooManyResult", true);
    }
    model.addAttribute("searchField", request.getParameter("searchField"));
    model.addAttribute("tabForm", tabForm);
    model.addAttribute("searchKaliForm", tabForm);

    return RESULT_VIEW;
  }
}
