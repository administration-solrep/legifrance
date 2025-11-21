package fr.gouv.lf.www.search.controller.cnil;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCnilForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchCnilControllerImpl extends AbstractSearchController implements SearchCnilController {

  @GetMapping(value = "/search/cnil")
  @Override
  public String getCnilResults(HttpServletRequest request, Model model) {
    resetMenu(model);
    this.searchCnilForm = new SearchCnilForm(request);

    initSearch(this.searchCnilForm, model, SearchTab.CNIL, request);

    // Mise a jour des facettes a partir des elements selectionnes.
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(CnilFacet.TYPE.getField(), this.searchCnilForm.getSelectedFacetNature());
    facettes.put(CnilFacet.NATURE_DELIB.getField(), this.searchCnilForm.getSelectedFacetNatureDelib());
    ResultContainerDTO lstResults = null;

    if (this.searchCnilForm.getPage() * this.searchCnilForm.getPageSize() < 10000) {
      // Recherche des documents CNIL.
      lstResults = this.searchService.searchCNIL(this.searchCnilForm, facettes);
      PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), this.searchCnilForm);

      // Ajout des facettes au formulaire de recherche pour restitution dans la vue.
      this.searchCnilForm.updateFacetFromSearchResults(
          lstResults.getFacets().get(CnilFacet.TYPE.getField()), CnilFacet.TYPE.getName());
      this.searchCnilForm.updateFacetFromSearchResults(
          lstResults.getFacets().get(CnilFacet.NATURE_DELIB.getField()), CnilFacet.NATURE_DELIB.getName());

      model.addAttribute(SearchTab.CNIL.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.CNIL.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CNIL.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
        model.addAttribute("pageInfo", null);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
          model.addAttribute("searchParameter", searchParameter);

    } else {
      this.searchCnilForm.setPage(0);
      this.searchCnilForm.setPageSize(0);
      lstResults = this.searchService.searchCNIL(this.searchCnilForm,facettes);
      model.addAttribute(SearchTab.CNIL.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CNIL.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", true);
    }

    model.addAttribute("tabForm", this.searchCnilForm);

    return RESULT_VIEW;
  }

}
