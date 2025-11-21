package fr.gouv.lf.www.search.controller.circ;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchCircControllerImpl extends AbstractSearchController implements SearchCircController {

  @RequestMapping(value = "/search/circ", method = RequestMethod.GET)
  @Override
  public String getCircResults(HttpServletRequest request, Model model) {

    resetMenu(model);
    searchCircForm = new SearchCircForm(request);

    initSearch(searchCircForm, model, SearchTab.CIRC, request);

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(CircFacet.DOMAINE.getField(), searchCircForm.getSelectedFacetDomaine());
    facettes.put(CircFacet.MIN_CONCERNE.getField(), searchCircForm.getSelectedFacetMinConcerne());
    facettes.put(CircFacet.MIN_DEPOSANT.getField(), searchCircForm.getSelectedFacetMinDeposant());
    facettes.put(CircFacet.MOTS_CLEFS.getField(), searchCircForm.getSelectedFacetMotsClefs());
    facettes.put(CircFacet.OPPOSABILITE.getField(), searchCircForm.getSelectedFacetOpposabilite());
    ResultContainerDTO lstResults = null;

    if (searchCircForm.getPage() * searchCircForm.getPageSize() < 10000) {
      lstResults = searchService.searchCirc(searchCircForm, facettes);
      PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchCircForm);

      searchCircForm.updateFacetDomaine(lstResults.getFacets().get(CircFacet.DOMAINE.getField()));
      searchCircForm.updateFacetMinConcerne(lstResults.getFacets().get(CircFacet.MIN_CONCERNE.getField()));
      searchCircForm.updateFacetMinDepo(lstResults.getFacets().get(CircFacet.MIN_DEPOSANT.getField()));
      searchCircForm.updateFacetMotsCle(lstResults.getFacets().get(CircFacet.MOTS_CLEFS.getField()));
      searchCircForm.updateFacetOpposabilite(lstResults.getFacets().get(CircFacet.OPPOSABILITE.getField()));

      model.addAttribute(SearchTab.CIRC.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.CIRC.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CIRC.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      model.addAttribute("pageInfo", null);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchCircForm.setPage(0);
      searchCircForm.setPageSize(0);
      lstResults = searchService.searchCirc(searchCircForm, facettes);
      model.addAttribute(SearchTab.CIRC.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CIRC.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", true);
    }
    model.addAttribute("tabForm", searchCircForm);

    return RESULT_VIEW;
  }

}
