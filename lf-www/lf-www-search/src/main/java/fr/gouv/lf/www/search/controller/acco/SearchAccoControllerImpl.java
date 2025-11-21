package fr.gouv.lf.www.search.controller.acco;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchAccoControllerImpl extends AbstractSearchController implements SearchAccoController {

  @RequestMapping(value = "/search/acco", method = RequestMethod.GET)
  @Override
  public String getAccoResults(HttpServletRequest request, Model model) {

    resetMenu(model);
    searchAccoForm = new SearchAccoForm(request);

    initSearch(searchAccoForm, model, SearchTab.ACCO, request);

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(AccoFacet.SIGNATAIRE.getField(), searchAccoForm.getSelectedFacetteSyndicat());
    facettes.put(AccoFacet.THEME.getField(), searchAccoForm.getSelectedFacetTheme());
    AccoResultContainerDTO lstResults = null;

    if (searchAccoForm.getPage() * searchAccoForm.getPageSize() < 10000) {
      lstResults = searchService.searchAcco(searchAccoForm, facettes);
      PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchAccoForm);

      searchAccoForm.updateFacetteSyndicat(lstResults.getFacets().get(AccoFacet.SIGNATAIRE.getField()));
      searchAccoForm.updateFacetTheme(lstResults.getFacets().get(AccoFacet.THEME.getField()));

      model.addAttribute(SearchTab.ACCO.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.ACCO.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.ACCO.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      model.addAttribute("pageInfo", null);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchAccoForm.setPage(0);
      searchAccoForm.setPageSize(0);
      lstResults = searchService.searchAcco(searchAccoForm, facettes);
      model.addAttribute(SearchTab.ACCO.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.ACCO.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", true);
    }
    model.addAttribute("tabForm", searchAccoForm);
    return RESULT_VIEW;
  }

}
