package fr.gouv.lf.www.search.controller.constit;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchConstitForm;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchConstitControllerImpl extends AbstractSearchController implements SearchConstitController {

  @RequestMapping(value = "/search/constit", method = RequestMethod.GET)
  @Override
  public String getConstitResults(HttpServletRequest request, Model model) {
    resetMenu(model);
    searchConstitForm = new SearchConstitForm(request);
    initSearch(searchConstitForm, model, SearchTab.CONSTIT, request);
    ResultContainerDTO lstResults = null;

    if (searchConstitForm.getPage() * searchConstitForm.getPageSize() < 10000) {
      lstResults = searchService.searchConstitJuris(searchConstitForm,
        searchConstitForm.getAllSelectedFacetWithNameKey());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.SOLUTION_CONSTIT.getName()),
        ConstitFacet.SOLUTION_CONSTIT.getName());

      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.SOLUTION_ELECT.getName()),
        ConstitFacet.SOLUTION_ELECT.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.SOLUTION_AUTRE.getName()),
        ConstitFacet.SOLUTION_AUTRE.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_AUTRE.getName()),
        ConstitFacet.NATURE_AUTRE.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_CONSTIT.getName()),
        ConstitFacet.NATURE_CONSTIT.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_ELCT.getName()),
        ConstitFacet.NATURE_ELCT.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_NORME_AUTRE.getName()),
        ConstitFacet.NATURE_NORME_AUTRE.getName());

      PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchConstitForm);
      model.addAttribute(SearchTab.CONSTIT.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.CONSTIT.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CONSTIT.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      SearchDTO pageInfo = new SearchDTO();
      pageInfo.setCurPage(searchConstitForm.getPage());
      pageInfo.setPageSize(searchConstitForm.getPageSize());
      model.addAttribute("pageInfo", pageInfo);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchConstitForm.setPage(0);
      searchConstitForm.setPageSize(0);
      lstResults = searchService.searchConstitJuris(searchConstitForm, searchConstitForm.getAllSelectedFacetWithNameKey());
      model.addAttribute("tooManyResult", true);
      model.addAttribute(SearchTab.CONSTIT.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.CONSTIT.getResultNumberVarName(), lstResults.getTotalResultNumber());
    }
    List<Breadcrumb> lstCrumbs = new ArrayList<>();
    lstCrumbs = getListBreadCrumbForJuri(Menu.CONSTIT.getResourceLabel().replaceAll("<br/>", " "), Menu.CONSTIT.getUrlAcces());
    model.addAttribute("breadcrumbList", getListBreadCrumbForJuri(Menu.CONSTIT.getResourceLabel().replaceAll("<br/>", " "), Menu.CONSTIT.getUrlAcces()));
    model.addAttribute("metadescription", getMetaDescription(lstCrumbs));
    model.addAttribute("tabForm", searchConstitForm);
    model.addAttribute("searchConstitForm", searchConstitForm);

    return RESULT_VIEW;
  }
}
