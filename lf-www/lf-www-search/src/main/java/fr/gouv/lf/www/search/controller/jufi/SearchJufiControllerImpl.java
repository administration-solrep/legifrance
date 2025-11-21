package fr.gouv.lf.www.search.controller.jufi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import fr.gouv.lf.www.utils.PagerUtils;

/**
 * Controller utilise pour la recherche paginee des documents issus du fonds
 * "Jurisprudence judiciaire".
 *
 * @author Sopra-Steria.
 */
@Controller
@SessionScope
public class SearchJufiControllerImpl extends AbstractSearchController implements SearchJufiController {

  @Override
  public String getJufiResults(HttpServletRequest request, Model model) {
    resetMenu(model);
    this.searchJufiForm = new SearchJufiForm(request);
    initSearch(this.searchJufiForm, model, SearchTab.JUFI, request);

    // Recuperation des valeurs de facettes venant de la recherche avancee
    // (filtres).
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(JufiFacet.PUBLICATION_RECUEIL.getField(), this.searchJufiForm.getSelectedFacetPublication());
    facettes.put(JufiFacet.JURIDICTION_NATURE.getField(), this.searchJufiForm.getSelectedFacetJuridiction());
    ResultContainerDTO resultContainerDTO = null;

    if (this.searchJufiForm.getPage() * this.searchJufiForm.getPageSize() < 10000) {
      // Recherche des documentsdu fonds "Jurisprudence financiere".
      resultContainerDTO = this.searchService.searchJufi(this.searchJufiForm, facettes);

      // Calcul de la pagination.
      PagerUtils.calculPage(model, resultContainerDTO.getTotalResultNumber(), this.searchJufiForm);

      // Mise a jour des facettes.
      Map<String, FacetDTO> facets = resultContainerDTO.getFacets();
      if(MapUtils.isNotEmpty(facets)) {
        this.searchJufiForm.updateFacetFromSearchResults(facets.get(JufiFacet.JURIDICTION_NATURE.getField()), JufiFacet.JURIDICTION_NATURE.getName());
        this.searchJufiForm.updateFacetFromSearchResults(facets.get(JufiFacet.PUBLICATION_RECUEIL.getField()), JufiFacet.PUBLICATION_RECUEIL.getName());
      }

      // Alimentation du modele.
      model.addAttribute("nbJufiResults", resultContainerDTO.getTotalResultNumber());
      model.addAttribute(SearchTab.JUFI.getResultListVarName(), resultContainerDTO.getResults());
      model.addAttribute(SearchTab.JUFI.getResultFilterVarName(), resultContainerDTO.getTotalResultNumber());
      model.addAttribute(SearchTab.JUFI.getResultNumberVarName(), resultContainerDTO.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
          SearchDTO pageInfo = new SearchDTO();
          pageInfo.setCurPage(searchJufiForm.getPage());
          pageInfo.setPageSize(searchJufiForm.getPageSize());
          model.addAttribute("pageInfo", pageInfo);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
          model.addAttribute("searchParameter", searchParameter);

    } else {
      this.searchJufiForm.setPage(0);
      this.searchJufiForm.setPageSize(0);
      resultContainerDTO = this.searchService.searchJufi(this.searchJufiForm, facettes);
      model.addAttribute(SearchTab.JUFI.getResultFilterVarName(), resultContainerDTO.getTotalResultNumber());
      model.addAttribute(SearchTab.JUFI.getResultNumberVarName(), resultContainerDTO.getTotalResultNumber());
      model.addAttribute("tooManyResult", true);
        }
    List<Breadcrumb> lstCrumbs = new ArrayList<>();
    lstCrumbs = getListBreadCrumbForJuri(Menu.JUFI.getResourceLabel().replaceAll("<br/>", " "), Menu.JUFI.getUrlAcces());
    model.addAttribute("breadcrumbList", getListBreadCrumbForJuri(Menu.JUFI.getResourceLabel().replaceAll("<br/>", " "), Menu.JUFI.getUrlAcces()));
    model.addAttribute("metadescription", getMetaDescription(lstCrumbs));
    model.addAttribute("tabForm", this.searchJufiForm);
    return RESULT_VIEW;
  }

}
