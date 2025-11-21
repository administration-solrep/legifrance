package fr.gouv.lf.www.search.controller.all;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchAllForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@Scope("session")
public class SearchAllControllerImpl extends AbstractSearchController
  implements SearchAllController {

  @Autowired
  protected SearchAllForm searchAllForm;

  @RequestMapping(value = "/search/all", method = RequestMethod.GET)
  @Override
  public String getAllResults(HttpServletRequest request, Model model) {
    resetMenu(model);
    searchAllForm = new SearchAllForm(request);
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(AllFacet.FOND.getField(), searchAllForm.getSelectedFacetFond());
    ResultContainerDTO lstResults = null;

    initSearch(searchAllForm, model, SearchTab.ALL, request);
    if (searchAllForm.getPage() * searchAllForm.getPageSize() < 10000) {
      lstResults = searchService.searchAll(searchAllForm, facettes);
      searchAllForm.updateFacetFond(lstResults.getFacets().get(AllFacet.FOND.getName()));

      PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchAllForm);
      model.addAttribute(SearchTab.ALL.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.ALL.getResultFilterVarName(),
        lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.ALL.getResultNumberVarName(),
        lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      model.addAttribute("pageInfo", null);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchAllForm.setPage(0);
      searchAllForm.setPageSize(0);
      lstResults = searchService.searchAll(searchAllForm, facettes);
      model.addAttribute(SearchTab.ALL.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.ALL.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", true);
    }

    model.addAttribute("tabForm", searchAllForm);
    return RESULT_VIEW;

  }

}
