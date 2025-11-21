package fr.gouv.lf.www.search.controller.cetat;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchCetatAjaxControllerImpl extends AbstractSearchController
  implements SearchCetatAjaxController {

  @Override
  public JSONResult getCetatResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);

    JSONResult result = new JSONResult();

    searchCetatForm = new SearchCetatForm(request);

    initSearch(searchCetatForm, thymeleafContext, SearchTab.CETAT);

    ResultContainerDTO lstResults = null;

    Map<String, String[]> facettes = new HashMap<>();
    String htmlContent = null;

    facettes.put(CetatFacet.PUBLICATION_RECUEIL.getField(),
      searchCetatForm.getSelectedFacetPublicationRecueil());
    facettes.putAll(searchCetatForm.getSelectedFacetJuridiction());
    facettes.put(CetatFacet.PDC_SEARCH_IN_ARBRO.getField(),
      searchCetatForm.getSelectedPdcArborescence());
    facettes.put(CetatFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getField(),
      searchCetatForm.getSelectedPdcArborescenceId());
    facettes.put(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField(),
      searchCetatForm.getSelectedFacetPdcCheckbox());

    if (searchCetatForm.getPage() * searchCetatForm.getPageSize() < 10000) {
      lstResults = searchService.searchAdminJuris(searchCetatForm, facettes);

      PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchCetatForm);

      // Mise à jour des données avec le retour de la réponse
      searchCetatForm.updateFacetPublicationRecueil(
        lstResults.getFacets().get(CetatFacet.PUBLICATION_RECUEIL.getField()));
      searchCetatForm.updateFacetJuridiction(
        lstResults.getFacets().get(CetatFacet.JURIDICTION_NATURE.getField()));
      searchCetatForm.updateFacetRestreindreArret(
        lstResults.getFacets().get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField()));

      searchCetatForm.setPdcCheckbox(searchCetatForm.getCheckboxPdc().getHasSelectedValue());

      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchCetatForm.setPage(0);
      searchCetatForm.setPageSize(0);
      lstResults = searchService.searchAdminJuris(searchCetatForm, facettes);
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }

    thymeleafContext.setVariable("id", "cetat");
    thymeleafContext.setVariable(REQUETE, searchCetatForm.getQuery());
    thymeleafContext.setVariable("searchCetatForm", searchCetatForm);
    thymeleafContext.setVariable("tabForm", searchCetatForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    SearchDTO pageInfo = new SearchDTO();
    pageInfo.setCurPage(searchCetatForm.getPage());
    pageInfo.setPageSize(searchCetatForm.getPageSize());
    thymeleafContext.setVariable("pageInfo", pageInfo);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContentCetat", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchCetatForm(searchCetatForm));

    return result;
  }

}
