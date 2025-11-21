package fr.gouv.lf.www.search.controller.juri;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchJuriForm;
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
public class SearchJuriAjaxControllerImpl extends AbstractSearchController implements SearchJuriAjaxController {

  @Autowired
  protected SearchJuriForm searchJuriForm;

  @Override
  public JSONResult getJuriResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();

    searchJuriForm = new SearchJuriForm(request);

    initSearch(searchJuriForm, thymeleafContext, SearchTab.JURI);

    ResultContainerDTO lstResults = null;
    String htmlContent = null;

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(JuriFacet.CASSATION_DECISION_ATTAQUEE.getField(),
      searchJuriForm.getSelectedFacetCassationDecisionAttaquee());
    facettes.put(JuriFacet.CASSATION_FORMATION.getField(),
      searchJuriForm.getSelectedFacetCassationFormation());
    facettes.put(JuriFacet.CASSATION_NATURE_DECISION.getField(),
      searchJuriForm.getSelectedFacetCassationNatureDecision());
    facettes.put(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField(),
      searchJuriForm.getSelectedFacetCassationTypePublicationBulletin());
    facettes.put(JuriFacet.APPEL_SIEGE_APPEL.getField(),
      searchJuriForm.getSelectedFacetAppelSiegeAppel());
    facettes.put(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField(),
      searchJuriForm.getSelectedFacetPremierDegreTypeJuridiction());
    facettes.put(JuriFacet.PDC_SEARCH_IN_ARBRO.getField(),
      searchJuriForm.getSelectedPdcArborescence());
    facettes.put(JuriFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getField(),
      searchJuriForm.getSelectedPdcArborescenceId());
    facettes.put(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField(),
      searchJuriForm.getSelectedFacetPdcCheckbox());

    String[] juridictions = DataValidationUtil.validateText(
      request.getParameterValues(JuriFacet.JURIDICTION_JUDICIAIRE.getName()),
      Action.TEXT);
    if (juridictions != null && juridictions.length > 0) {
      facettes.put(JuriFacet.JURIDICTION_JUDICIAIRE.getField(), juridictions);
    }

    if (searchJuriForm.getPage() * searchJuriForm.getPageSize() < 10000) {
      lstResults = searchService.searchJuris(searchJuriForm, facettes);
      searchJuriForm.updateFacetCassationDecisionAttaquee(
        lstResults.getFacets().get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getField()));
      searchJuriForm.updateFacetCassationNatureDecision(
        lstResults.getFacets().get(JuriFacet.CASSATION_NATURE_DECISION.getField()));
      searchJuriForm.updateFacetCassationFormation(
        lstResults.getFacets().get(JuriFacet.CASSATION_FORMATION.getField()));
      searchJuriForm.updateFacetCassationTypePublicationBulletin(lstResults.getFacets()
        .get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField()));
      searchJuriForm.updateFacetAppelSiegeAppel(
        lstResults.getFacets().get(JuriFacet.APPEL_SIEGE_APPEL.getField()));
      searchJuriForm.updateFacetPremierDegreTypeJuridiction(
        lstResults.getFacets().get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField()));
      searchJuriForm.updateFacetRestreindreArret(
        lstResults.getFacets().get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField()));

      searchJuriForm.setPdcCheckbox(searchJuriForm.getCheckboxPdc().getHasSelectedValue());


      PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchJuriForm);
      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchJuriForm.setPage(0);
      searchJuriForm.setPageSize(0);
      lstResults = searchService.searchJuris(searchJuriForm, facettes);
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }
    thymeleafContext.setVariable("id", "juri");
    thymeleafContext.setVariable(REQUETE, searchJuriForm.getQuery());
    thymeleafContext.setVariable("searchJuriForm", searchJuriForm);
    thymeleafContext.setVariable("tabForm", searchJuriForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    SearchDTO pageInfo = new SearchDTO();
    pageInfo.setCurPage(searchJuriForm.getPage());
    pageInfo.setPageSize(searchJuriForm.getPageSize());
    thymeleafContext.setVariable("pageInfo", pageInfo);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContent", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchJuriForm(searchJuriForm));

    return result;
  }

}
