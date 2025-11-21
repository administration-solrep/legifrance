package fr.gouv.lf.www.search.controller.juri;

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

import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchJuriForm;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchDTO;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchJuriControllerImpl extends AbstractSearchController implements SearchJuriController {

  @RequestMapping(value = "/search/juri", method = RequestMethod.GET)
  @Override
  public String getJuriResults(HttpServletRequest request, Model model) {
    resetMenu(model);
    searchJuriForm = new SearchJuriForm(request);
    initSearch(searchJuriForm, model, SearchTab.JURI, request);

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(JuriFacet.CASSATION_DECISION_ATTAQUEE.getField(), searchJuriForm.getSelectedFacetCassationDecisionAttaquee());
    facettes.put(JuriFacet.CASSATION_FORMATION.getField(), searchJuriForm.getSelectedFacetCassationFormation());
    facettes.put(JuriFacet.CASSATION_NATURE_DECISION.getField(), searchJuriForm.getSelectedFacetCassationNatureDecision());
    facettes.put(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField(), searchJuriForm.getSelectedFacetCassationTypePublicationBulletin());
    facettes.put(JuriFacet.APPEL_SIEGE_APPEL.getField(), searchJuriForm.getSelectedFacetAppelSiegeAppel());
    facettes.put(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField(), searchJuriForm.getSelectedFacetPremierDegreTypeJuridiction());
    facettes.put(JuriFacet.PDC_SEARCH_IN_ARBRO.getField(), searchJuriForm.getSelectedPdcArborescence());
    facettes.put(JuriFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getField(), searchJuriForm.getSelectedPdcArborescenceId());
    facettes.put(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField(), searchJuriForm.getSelectedFacetPdcCheckbox());

    String[] juridictions = DataValidationUtil.validateText(
      request.getParameterValues(JuriFacet.JURIDICTION_JUDICIAIRE.getName()),
      Action.TEXT);
    if (juridictions != null && juridictions.length > 0) {
      facettes.put(JuriFacet.JURIDICTION_JUDICIAIRE.getField(), juridictions);
    }
    ResultContainerDTO lstResults = null;

    if (searchJuriForm.getPage() * searchJuriForm.getPageSize() < 10000) {
      // TODO ajouter les facettes
      lstResults = searchService.searchJuris(searchJuriForm, facettes);
      PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchJuriForm);

      searchJuriForm.updateFacetCassationNatureDecision(
        lstResults.getFacets().get(JuriFacet.CASSATION_NATURE_DECISION.getField()));
      searchJuriForm.updateFacetCassationFormation(
        lstResults.getFacets().get(JuriFacet.CASSATION_FORMATION.getField()));
      searchJuriForm.updateFacetCassationDecisionAttaquee(
        lstResults.getFacets().get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getField()));
      searchJuriForm.updateFacetCassationTypePublicationBulletin(lstResults.getFacets()
        .get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField()));
      searchJuriForm.updateFacetAppelSiegeAppel(
        lstResults.getFacets().get(JuriFacet.APPEL_SIEGE_APPEL.getField()));
      searchJuriForm.updateFacetPremierDegreTypeJuridiction(
        lstResults.getFacets().get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField()));
      searchJuriForm.updateFacetRestreindreArret(
        lstResults.getFacets().get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField()));

      searchJuriForm.setPdcCheckbox(searchJuriForm.getCheckboxPdc().getHasSelectedValue());

      model.addAttribute(SearchTab.JURI.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.JURI.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.JURI.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      SearchDTO pageInfo = new SearchDTO();
      pageInfo.setCurPage(searchJuriForm.getPage());
      pageInfo.setPageSize(searchJuriForm.getPageSize());
      model.addAttribute("pageInfo", pageInfo);

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      model.addAttribute("searchParameter", searchParameter);

    } else {
      searchJuriForm.setPage(0);
      searchJuriForm.setPageSize(0);
      lstResults = searchService.searchJuris(searchJuriForm, facettes);
      model.addAttribute(SearchTab.JURI.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.JURI.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute("tooManyResult", true);
    }
    List<Breadcrumb> lstCrumbs = new ArrayList<>();
    lstCrumbs = getListBreadCrumbForJuri(Menu.JUDI.getResourceLabel().replaceAll("<br/>", " "), Menu.JUDI.getUrlAcces());
    model.addAttribute("breadcrumbList", getListBreadCrumbForJuri(Menu.JUDI.getResourceLabel().replaceAll("<br/>", " "), Menu.JUDI.getUrlAcces()));
    model.addAttribute("metadescription", getMetaDescription(lstCrumbs));
    model.addAttribute("tabForm", searchJuriForm);
    return RESULT_VIEW;
  }

}
