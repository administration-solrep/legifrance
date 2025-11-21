package fr.gouv.lf.www.search.controller.cetat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchCetatControllerImpl extends AbstractSearchController
  implements SearchCetatController {

  @RequestMapping(value = "search/cetat", method = RequestMethod.GET)
  @Override
  public String getCetatResults(HttpServletRequest request, Model model) {
    resetMenu(model);
    searchCetatForm = new SearchCetatForm(request);

    initSearch(searchCetatForm, model, SearchTab.CETAT, request);
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(CetatFacet.PUBLICATION_RECUEIL.getField(), searchCetatForm.getSelectedFacetPublicationRecueil());
    facettes.putAll(searchCetatForm.getSelectedFacetJuridiction());
    facettes.put(CetatFacet.PDC_SEARCH_IN_ARBRO.getField(), searchCetatForm.getSelectedPdcArborescence());
    facettes.put(CetatFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getField(), searchCetatForm.getSelectedPdcArborescenceId());
    facettes.put(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField(), searchCetatForm.getSelectedFacetPdcCheckbox());
    ResultContainerDTO lstResults = null;

    if (searchCetatForm.getPage() * searchCetatForm.getPageSize() < 10000) {
      lstResults = searchService.searchAdminJuris(searchCetatForm, facettes);

      PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchCetatForm);

      searchCetatForm.updateFacetPublicationRecueil(
        lstResults.getFacets().get(CetatFacet.PUBLICATION_RECUEIL.getField()));
      searchCetatForm.updateFacetJuridiction(
        lstResults.getFacets().get(CetatFacet.JURIDICTION_NATURE.getField()));
      searchCetatForm.updateFacetRestreindreArret(
        lstResults.getFacets().get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField()));

      searchCetatForm.setPdcCheckbox(searchCetatForm.getCheckboxPdc().getHasSelectedValue());


      model.addAttribute("nbCetatResultsAffiner", lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CETAT.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.CETAT.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CETAT.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      SearchDTO pageInfo = new SearchDTO();
      pageInfo.setCurPage(searchCetatForm.getPage());
      pageInfo.setPageSize(searchCetatForm.getPageSize());
      model.addAttribute("pageInfo", pageInfo);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchCetatForm.setPage(0);
      searchCetatForm.setPageSize(0);
      lstResults = searchService.searchAdminJuris(searchCetatForm, facettes);
      model.addAttribute(SearchTab.CETAT.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CETAT.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", true);
    }
    List<Breadcrumb> lstCrumbs = new ArrayList<>();
    lstCrumbs = getListBreadCrumbForJuri(Menu.ADMIN.getResourceLabel().replaceAll("<br/>", " "), Menu.ADMIN.getUrlAcces());
    model.addAttribute("breadcrumbList", getListBreadCrumbForJuri(Menu.ADMIN.getResourceLabel().replaceAll("<br/>", " "), Menu.ADMIN.getUrlAcces()));
    model.addAttribute("metadescription", getMetaDescription(lstCrumbs));
    model.addAttribute("tabForm", searchCetatForm);

    return RESULT_VIEW;
  }
}
